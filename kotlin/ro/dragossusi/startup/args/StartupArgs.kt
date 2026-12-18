package ro.dragossusi.startup.args

import androidx.compose.ui.unit.DpSize
import kotlinx.io.files.Path

data class StartupArgs(
    val iniFilePath: Path?,
    val topBarEnabled: TopBarEnabled,
    val darkMode: DarkMode,
    val legacyCommunication: Boolean,
    val remoteHost: String?,
    val grpcPort: Int,
    val rpcPort: Int,
    val screenSize: DpSize,
    val density: Double
)
