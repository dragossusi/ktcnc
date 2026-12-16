package ro.dragossusi.frontend.app.config

sealed interface Communication {
    data object Local : Communication
    data class Remote(
        val host: String,
        val grpcPort: Int = DEFAULT_GRPC_PORT,
        val rpcPort: Int = DEFAULT_RPC_PORT,
    ) : Communication {
        val grpcTarget: String
            get() = if (host.contains(":")) host else "$host:$grpcPort"

        companion object {
            const val DEFAULT_GRPC_PORT = 50051
            const val DEFAULT_RPC_PORT = 8080
        }
    }
}
