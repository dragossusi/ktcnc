package ro.dragossusi.frontend.app

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import app.AppModePicker
import app.RemoteHostPicker
import ro.dragossusi.frontend.app.config.Communication
import ro.dragossusi.startup.args.StartupArgs
import themes.AppTheme

@Composable
fun ApplicationScope.CommunicationPickerWindow(
    startupArgs: StartupArgs,
    modifier: Modifier = Modifier,
    onCommunication: (Communication) -> Unit,
) {
    Window(
        onCloseRequest = this::exitApplication,
        title = "KtCnc",
        undecorated = !startupArgs.topBarEnabled.enabled
    ) {
        val showRemotePicker = remember { mutableStateOf(false) }

        AppTheme(startupArgs.darkMode) {
            Surface {
                if (showRemotePicker.value) {
                    RemoteHostPicker(
                        onHostPick = { host, grpcPort, rpcPort ->
                            onCommunication(
                                Communication.Remote(
                                    host = host,
                                    grpcPort = grpcPort,
                                    rpcPort = rpcPort,
                                )
                            )
                        },
                        initialHost = startupArgs.remoteHost ?: "localhost",
                        initialGrpcPort = startupArgs.grpcPort,
                        initialRpcPort = startupArgs.rpcPort,
                        modifier = modifier,
                    )
                } else {
                    AppModePicker(
                        onLocalClick = { onCommunication(Communication.Local) },
                        onRemoteClick = { showRemotePicker.value = true },
                        modifier = modifier
                    )
                }
            }
        }
    }
}
