package ro.dragossusi.ktcnc.server.routing

import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.rpc.krpc.ktor.server.Krpc
import kotlinx.rpc.krpc.ktor.server.rpc
import kotlinx.rpc.krpc.serialization.json.json
import okio.FileSystem
import okio.Path.Companion.toPath
import ro.dragossusi.ktcnc.rpc.FileSystemService
import ro.dragossusi.ktcnc.server.service.FileSystemServiceImpl

fun Application.configureRouting() {
    install(Krpc)

    routing {
        rpc("/files") {
            rpcConfig {
                serialization {
                    json()
                }
            }

            registerService<FileSystemService> {
                FileSystemServiceImpl(
                    "/".toPath(),
                    FileSystem.SYSTEM,
                )
            }
        }
    }
}
