package ro.dragossusi.data.linuxcnc.remote

data class RemoteEndpoint(
    val host: String,
    val rpcPort: Int = 8080,
)
