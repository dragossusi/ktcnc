package ro.dragossusi.frontend.app.di

import StatusWatcher
import androidx.compose.runtime.Composable
import com.mindovercnc.linuxcnc.di.DomainModule
import com.mindovercnc.linuxcnc.di.EditorModule
import com.mindovercnc.linuxcnc.di.KtLcncModule
import com.mindovercnc.linuxcnc.di.ParseFactoryModule
import com.mindovercnc.linuxcnc.di.startupModule
import okio.FileSystem
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.compose.withDI
import org.kodein.di.instance
import ro.dragossusi.backend.database.di.databaseModule
import ro.dragossusi.data.common.impl.di.CommonDataModule
import ro.dragossusi.data.gcode.local.di.GCodeLocalModule
import ro.dragossusi.data.lathehal.local.di.LatheHalLocalDataModule
import ro.dragossusi.data.lathetools.local.di.ToolsLocalModule
import ro.dragossusi.data.linuxcnc.local.di.LinuxcncLegacyDataModule
import ro.dragossusi.data.settings.local.di.SettingsLocalModule
import ro.dragossusi.dispatcher.DispatchersModule
import ro.dragossusi.editor.reader.EditorReader
import ro.dragossusi.editor.reader.FileEditorReader
import ro.dragossusi.frontend.app.Files
import ro.dragossusi.frontend.app.config.AppConfig
import ro.dragossusi.frontend.app.config.Communication
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

val BaseAppModule =
    DI.Module("base_app") {
        importAll(
            DispatchersModule,
            EditorModule,
            databaseModule(),
            DomainModule,
        )
        bindSingleton { StatusWatcher(instance(), instance(), instance()) }

        // TODO change based on platform
        bindSingleton<EditorReader> { FileEditorReader }
    }

@OptIn(ExperimentalTime::class)
val SystemModule =
    DI.Module("system") {
        bindSingleton { FileSystem.SYSTEM }
        bindSingleton<Clock> { Clock.System }
    }

val LocalDataModule = DI.Module("local_data") {
    importAll(
        LinuxcncLegacyDataModule,
        LatheHalLocalDataModule,
        ToolsLocalModule,
        GCodeLocalModule,
        SettingsLocalModule
    )
}

// TODO: wire remote data modules once data/*/remote are migrated to Bazel
val RemoteDataModule = DI.Module("remote_data") {}

fun appDi(appConfig: AppConfig) = DI.Module("app") {
    val dataModule =
        when (appConfig.communication) {
            Communication.Local -> LocalDataModule
            is Communication.Remote -> RemoteDataModule
        }

    val iniModule = startupModule(appConfig.iniFile)

    importAll(
        KtLcncModule,
        iniModule,
        BaseAppModule,
        SystemModule,
        CommonDataModule,
        dataModule,
        ParseFactoryModule,
        initializerModule(appConfig),
    )

    bindProvider(tag = "app_dir") { Files.appDir }
}

@Composable
fun withAppDi(
    appConfig: AppConfig,
    content: @Composable () -> Unit,
) {
    withDI(
        appDi(appConfig),
        content = content
    )
}
