package ro.dragossusi.ktcnc.server.routing

import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.rpc.krpc.ktor.server.Krpc
import kotlinx.rpc.krpc.ktor.server.rpc
import kotlinx.rpc.krpc.serialization.json.json
import okio.FileSystem
import okio.Path.Companion.toPath
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.direct
import org.kodein.di.instance
import ro.dragossusi.backend.database.di.databaseModule
import ro.dragossusi.data.gcode.api.GCodeInterpreterRepository
import ro.dragossusi.data.gcode.local.di.GCodeLocalModule
import ro.dragossusi.data.lathetools.local.di.ToolsLocalModule
import ro.dragossusi.data.linuxcnc.api.IniFilePath
import ro.dragossusi.data.linuxcnc.api.LinuxCncToolsRepository
import ro.dragossusi.data.linuxcnc.api.ToolFilePath
import ro.dragossusi.data.linuxcnc.api.VarFilePath
import ro.dragossusi.data.linuxcnc.api.VarFileRepository
import ro.dragossusi.data.linuxcnc.local.IniFileRepositoryLocal
import ro.dragossusi.data.linuxcnc.local.LinuxCncToolsRepositoryLocal
import ro.dragossusi.data.linuxcnc.local.VarFileRepositoryLocal
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.ktcnc.rpc.FileSystemService
import ro.dragossusi.ktcnc.rpc.LinuxCncFilesService
import ro.dragossusi.ktcnc.rpc.ToolsService
import ro.dragossusi.ktcnc.server.service.FileSystemServiceImpl
import ro.dragossusi.ktcnc.server.service.LinuxCncFilesServiceImpl
import ro.dragossusi.ktcnc.server.service.ToolsServiceImpl

fun Application.configureRouting() {
    install(Krpc)

    val iniPathEnv = System.getenv("KTCNC_INI_FILE")?.takeIf { it.isNotBlank() }
    val ioDispatcher = IoDispatcher(Dispatchers.IO)

    val iniRepository = iniPathEnv?.let { IniFileRepositoryLocal(IniFilePath(it.toPath())) }
    val iniFile = iniRepository?.getIniFile()

    val programRoot = (
        System.getenv("KTCNC_PROGRAM_DIR")?.takeIf { it.isNotBlank() }?.toPath()
            ?: iniFile?.programDir
            ?: "/".toPath()
        )
    val dataDir = (
        System.getenv("KTCNC_DATA_DIR")?.takeIf { it.isNotBlank() }
            ?: (System.getProperty("user.home") + "/.ktcnc")
        ).toPath()

    if (!FileSystem.SYSTEM.exists(dataDir)) {
        FileSystem.SYSTEM.createDirectories(dataDir)
    }

    val di = DI {
        bindProvider(tag = "app_dir") { dataDir }
        bindSingleton { ioDispatcher }
        importAll(
            databaseModule(),
            ToolsLocalModule,
        )
        if (iniPathEnv != null && iniFile != null) {
            bindSingleton { IniFilePath(iniPathEnv.toPath()) }
            bindSingleton { ToolFilePath(iniFile.toolTableFile) }
            bindSingleton { VarFilePath(iniFile.parameterFile) }
            import(GCodeLocalModule)
        }
    }.direct

    val toolsRepo: LinuxCncToolsRepository? = iniFile?.let {
        LinuxCncToolsRepositoryLocal(ioDispatcher, ToolFilePath(it.toolTableFile), FileSystem.SYSTEM)
    }
    val varFileRepo: VarFileRepository? = iniFile?.let {
        VarFileRepositoryLocal(ioDispatcher, VarFilePath(it.parameterFile), FileSystem.SYSTEM)
    }
    val gCodeRepo: GCodeInterpreterRepository? = if (iniPathEnv != null && iniFile != null) {
        di.instance()
    } else {
        null
    }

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
                    FileSystem.SYSTEM,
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
                    gCodeInterpreterRepository = gCodeRepo,
                )
            }
        }
    }
}
