@file:Suppress("FunctionName")

package ro.dragossusi.frontend.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.application
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import mu.KotlinLogging
import kotlinx.io.files.SystemFileSystem
import ro.dragossusi.frontend.app.config.AppConfig
import ro.dragossusi.frontend.app.config.Communication
import ro.dragossusi.frontend.app.di.withAppDi
import ro.dragossusi.frontend.app.startup.StartupWindow
import ro.dragossusi.startup.args.ArgProcessor
import ro.dragossusi.startup.args.StartupArgs

fun main(args: Array<String>) {
    val logger = KotlinLogging.logger("Main")

    val startupArgs = ArgProcessor(SystemFileSystem).process(args)

    logger.info("Starting app with args $startupArgs")

    val componentContext = createComponentContext()
    application {
        val (appConfig, setAppConfig) = remember {
            mutableStateOf(createAppConfig(startupArgs))
        }

        if (appConfig == null) {
            CommunicationPickerWindow(
                startupArgs,
                modifier = Modifier.fillMaxSize(),
                onCommunication = { communication -> setAppConfig(startupArgs.toAppConfig(communication)) },
            )
        } else {
            MainApplication(
                appConfig,
                componentContext
            )
        }
    }
}

@Composable
private fun ApplicationScope.MainApplication(
    appConfig: AppConfig,
    componentContext: ComponentContext
) {
    withAppDi(appConfig) {
        val (initialised, setInitialised) = rememberSaveable { mutableStateOf(false) }
        if (initialised) {
            AppWindow(appConfig, componentContext)
        } else {
            StartupWindow(appConfig) { setInitialised(true) }
        }
    }
}

private fun createAppConfig(startupArgs: StartupArgs): AppConfig? {
    if (startupArgs.legacyCommunication) {
        return startupArgs.toAppConfig(Communication.Local)
    }
    startupArgs.remoteHost?.let { host ->
        return startupArgs.toAppConfig(
            Communication.Remote(
                host = host,
                grpcPort = startupArgs.grpcPort,
                rpcPort = startupArgs.rpcPort,
            )
        )
    }
    return null
}

private fun StartupArgs.toAppConfig(communication: Communication) =
    AppConfig(
        iniFilePath,
        communication,
        screenSize,
        topBarEnabled.enabled,
        darkMode,
        density
    )

private fun createComponentContext(): ComponentContext {
    val lifecycle = LifecycleRegistry()
    val backDispatcher = BackDispatcher()
    return DefaultComponentContext(lifecycle = lifecycle, backHandler = backDispatcher)
}
