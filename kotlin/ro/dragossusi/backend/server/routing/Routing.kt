package ro.dragossusi.ktcnc.server.routing

import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.rpc.krpc.ktor.server.Krpc
import kotlinx.rpc.krpc.ktor.server.rpc
import kotlinx.rpc.krpc.serialization.json.json
import okio.FileSystem
import okio.Path.Companion.toPath
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.direct
import org.kodein.di.instance
import ro.dragossusi.backend.database.di.databaseModule
import ro.dragossusi.data.lathetools.local.di.ToolsLocalModule
import ro.dragossusi.ktcnc.rpc.FileSystemService
import ro.dragossusi.ktcnc.rpc.ToolsService
import ro.dragossusi.ktcnc.server.service.FileSystemServiceImpl
import ro.dragossusi.ktcnc.server.service.ToolsServiceImpl

fun Application.configureRouting() {
    install(Krpc)

    val programRoot = (System.getenv("KTCNC_PROGRAM_DIR")?.takeIf { it.isNotBlank() } ?: "/").toPath()
    val dataDir = (
        System.getenv("KTCNC_DATA_DIR")?.takeIf { it.isNotBlank() }
            ?: (System.getProperty("user.home") + "/.ktcnc")
        ).toPath()

    if (!FileSystem.SYSTEM.exists(dataDir)) {
        FileSystem.SYSTEM.createDirectories(dataDir)
    }

    val di = DI {
        bindProvider(tag = "app_dir") { dataDir }
        importAll(
            databaseModule(),
            ToolsLocalModule,
        )
    }.direct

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
    }
}
