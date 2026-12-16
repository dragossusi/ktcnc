package ro.dragossusi.frontend.app.di

import com.mindovercnc.linuxcnc.initializer.KtlCncInitializer
import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.frontend.app.config.AppConfig
import ro.dragossusi.frontend.app.config.Communication
import ro.dragossusi.frontend.app.startup.AppDirInitializer
import ro.dragossusi.frontend.app.startup.StatusWatchInitializer
import ro.dragossusi.initializer.Initializer
import ro.dragossusi.initializer.SimpleInitializer

fun initializerModule(appConfig: AppConfig) = DI.Module("initializer") {
    bindSingleton { AppDirInitializer(instance()) }

    bindSingleton { StatusWatchInitializer(instance(), instance()) }

    if (appConfig.communication is Communication.Local) {
        import(LocalInitializerModule)
    }

    bindSingleton("app") {
        val appDirInitializer: AppDirInitializer = instance()
        val statusWatchInitializer: StatusWatchInitializer = instance()

        val steps = when (appConfig.communication) {
            Communication.Local -> listOf(
                appDirInitializer,
                instance<KtlCncInitializer>(),
                instance<Initializer>("database"),
                statusWatchInitializer,
            )
            is Communication.Remote -> listOf(
                appDirInitializer,
                statusWatchInitializer,
            )
        }

        SimpleInitializer(*steps.toTypedArray())
    }
}

val LocalInitializerModule = DI.Module("local_initializer") {
    bindSingleton { KtlCncInitializer(instance("app_dir")) }
}
