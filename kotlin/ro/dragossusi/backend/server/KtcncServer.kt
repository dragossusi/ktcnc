package ro.dragossusi.ktcnc.server

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import ro.dragossusi.ktcnc.server.grpc.GrpcServerConfig
import ro.dragossusi.ktcnc.server.grpc.GrpcServerProcessManager
import ro.dragossusi.ktcnc.server.routing.configureRouting

fun main(args: Array<String>) {
    val port =
        args.firstNotNullOfOrNull { arg ->
            arg.removePrefix("-port=").takeIf { it != arg }?.toIntOrNull()
        }
            ?: System.getenv("KTCNC_PORT")?.toIntOrNull()
            ?: 8080
    val host = System.getenv("KTCNC_HOST")?.takeIf { it.isNotBlank() } ?: "0.0.0.0"

    val grpcConfig = GrpcServerConfig.fromArgsAndEnv(args)
    val grpcManager = GrpcServerProcessManager(grpcConfig)
    grpcManager.start()

    try {
        embeddedServer(Netty, port = port, host = host) {
            monitor.subscribe(ApplicationStopped) {
                grpcManager.stop()
            }
            module()
        }.start(wait = true)
    } finally {
        grpcManager.stop()
    }
}

@Suppress("unused")
fun Application.module() {
    configureRouting()
}
