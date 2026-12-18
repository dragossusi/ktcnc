package ro.dragossusi.ktcnc.server.routing

import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.rpc.krpc.ktor.server.Krpc
import kotlinx.rpc.krpc.ktor.server.rpc
import kotlinx.rpc.krpc.serialization.json.json
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.direct
import org.kodein.di.instance
import ro.dragossusi.backend.database.KtcncDatabase
import ro.dragossusi.backend.database.di.databaseModule
import ro.dragossusi.data.lathetools.local.di.ToolsLocalModule
import ro.dragossusi.data.linuxcnc.api.IniFilePath
import ro.dragossusi.data.linuxcnc.api.LinuxCncToolsRepository
import ro.dragossusi.data.linuxcnc.api.ToolFilePath
import ro.dragossusi.data.linuxcnc.api.VarFilePath
import ro.dragossusi.data.linuxcnc.api.VarFileRepository
import ro.dragossusi.data.linuxcnc.local.IniFileRepositoryLocal
import ro.dragossusi.data.linuxcnc.local.LinuxCncToolsRepositoryLocal
import ro.dragossusi.data.linuxcnc.local.VarFileRepositoryLocal
import ro.dragossusi.data.settings.local.di.SettingsLocalModule
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.initializer.Initializer
import ro.dragossusi.ktcnc.rpc.FileSystemService
import ro.dragossusi.ktcnc.rpc.LinuxCncFilesService
import ro.dragossusi.ktcnc.rpc.SettingsService
import ro.dragossusi.ktcnc.rpc.ToolsService
import ro.dragossusi.ktcnc.server.service.FileSystemServiceImpl
import ro.dragossusi.ktcnc.server.service.LinuxCncFilesServiceImpl
import ro.dragossusi.ktcnc.server.service.SettingsServiceImpl
import ro.dragossusi.ktcnc.server.service.ToolsServiceImpl

fun Application.configureRouting() {
    install(Krpc)

    val iniPathEnv = System.getenv("KTCNC_INI_FILE")?.takeIf { it.isNotBlank() }
    val ioDispatcher = IoDispatcher(Dispatchers.IO)

    val iniRepository = iniPathEnv?.let { IniFileRepositoryLocal(IniFilePath(Path(it))) }
    val iniFile = iniRepository?.getIniFile()

    val rawProgramRoot = (
        System.getenv("KTCNC_PROGRAM_DIR")?.takeIf { it.isNotBlank() }?.let { Path(it) }
            ?: iniFile?.programDir
            ?: Path("/")
        )
    val programRoot =
        runCatching { SystemFileSystem.resolve(rawProgramRoot) }.getOrDefault(rawProgramRoot)
    val dataDir = Path(
        System.getenv("KTCNC_DATA_DIR")?.takeIf { it.isNotBlank() }
            ?: (System.getProperty("user.home") + "/.ktcnc")
    )

    if (!SystemFileSystem.exists(dataDir)) {
        SystemFileSystem.createDirectories(dataDir)
    }

    val di = DI {
        bindProvider(tag = "app_dir") { dataDir }
        bindSingleton { ioDispatcher }
        importAll(
            databaseModule(),
            ToolsLocalModule,
            SettingsLocalModule,
        )
    }.direct

    runBlocking {
        di.instance<Initializer>("database").initialise()
    }
    monitor.subscribe(ApplicationStopped) {
        di.instance<KtcncDatabase>().close()
    }

    val toolsRepo: LinuxCncToolsRepository? = iniFile?.let {
        LinuxCncToolsRepositoryLocal(ioDispatcher, ToolFilePath(it.toolTableFile), SystemFileSystem)
    }
    val varFileRepo: VarFileRepository? = iniFile?.let {
        VarFileRepositoryLocal(ioDispatcher, VarFilePath(it.parameterFile), SystemFileSystem)
    }

    val settingsService = SettingsServiceImpl(di.instance())

    routing {
        rpc("/files") {
            rpcConfig {
                serialization {
                    json()
                }
            }

            registerService<FileSystemService> {
                FileSystemServiceImpl(
                    programRoot,
                    SystemFileSystem,
                )
            }
        }

        rpc("/tools") {
            rpcConfig {
                serialization {
                    json()
                }
            }

            registerService<ToolsService> {
                ToolsServiceImpl(
                    latheToolRepository = di.instance(),
                    toolHolderRepository = di.instance(),
                    cuttingInsertsRepository = di.instance(),
                    workpieceMaterialRepository = di.instance(),
                    feedsAndSpeedsRepository = di.instance(),
                )
            }
        }

        rpc("/linuxcnc-files") {
            rpcConfig {
                serialization {
                    json()
                }
            }

            registerService<LinuxCncFilesService> {
                LinuxCncFilesServiceImpl(
                    toolsRepository = toolsRepo,
                    varFileRepository = varFileRepo,
                )
            }
        }

        rpc("/settings") {
            rpcConfig {
                serialization {
                    json()
                }
            }

            registerService<SettingsService> {
                settingsService
            }
        }
    }
}
