package ro.dragossusi.frontend.app.di

import StatusWatcher
import androidx.compose.runtime.Composable
import com.mindovercnc.linuxcnc.di.DomainModule
import com.mindovercnc.linuxcnc.di.EditorModule
import com.mindovercnc.linuxcnc.di.KtLcncModule
import com.mindovercnc.linuxcnc.di.ParseFactoryModule
import com.mindovercnc.linuxcnc.di.startupModule
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.rpc.krpc.ktor.client.installKrpc
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.compose.withDI
import org.kodein.di.instance
import ro.dragossusi.backend.database.di.databaseModule
import ro.dragossusi.data.common.impl.di.CommonDataModule
import ro.dragossusi.data.gcode.remote.di.GCodeRemoteModule
import ro.dragossusi.data.lathehal.local.di.LatheHalLocalDataModule
import ro.dragossusi.data.lathehal.remote.di.LatheHalRemoteDataModule
import ro.dragossusi.data.lathetools.local.di.ToolsLocalModule
import ro.dragossusi.data.lathetools.remote.di.ToolsRemoteModule
import ro.dragossusi.data.linuxcnc.local.di.LinuxcncLegacyDataModule
import ro.dragossusi.data.linuxcnc.remote.RemoteEditorReader
import ro.dragossusi.data.linuxcnc.remote.RemoteEndpoint
import ro.dragossusi.data.linuxcnc.remote.di.LinuxcncRemoteDataModule
import ro.dragossusi.data.settings.local.di.SettingsLocalModule
import ro.dragossusi.data.settings.remote.di.SettingsRemoteModule
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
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
            DomainModule,
        )
        bindSingleton { StatusWatcher(instance(), instance(), instance()) }
    }

@OptIn(ExperimentalTime::class)
val SystemModule =
    DI.Module("system") {
        bindSingleton<FileSystem> { SystemFileSystem }
        bindSingleton<Clock> { Clock.System }
    }

fun localDataModule(iniFile: Path) = DI.Module("local_data") {
    importAll(
        KtLcncModule,
        ParseFactoryModule,
        startupModule(iniFile),
        databaseModule(),
        LinuxcncLegacyDataModule,
        LatheHalLocalDataModule,
        ToolsLocalModule,
        SettingsLocalModule,
    )
    bindSingleton<EditorReader> { FileEditorReader }
}

fun remoteDataModule(remote: Communication.Remote) = DI.Module("remote_data") {
    bindSingleton { RemoteEndpoint(host = remote.host, rpcPort = remote.rpcPort) }
    bindSingleton<ManagedChannel> {
        ManagedChannelBuilder.forTarget(remote.grpcTarget)
            .usePlaintext()
            .build()
            .also { channel ->
                Runtime.getRuntime().addShutdownHook(Thread { channel.shutdown() })
            }
    }
    bindSingleton { LinuxCncGrpcKt.LinuxCncCoroutineStub(instance<ManagedChannel>()) }
    bindSingleton {
        HttpClient(CIO) {
            installKrpc()
        }.also { client ->
            Runtime.getRuntime().addShutdownHook(Thread { client.close() })
        }
    }
    importAll(
        LinuxcncRemoteDataModule,
        LatheHalRemoteDataModule,
        ToolsRemoteModule,
        GCodeRemoteModule,
        SettingsRemoteModule,
    )
    bindSingleton<EditorReader> { RemoteEditorReader(instance()) }
}

fun appDi(appConfig: AppConfig) = DI.Module("app") {
    val dataModule =
        when (val comm = appConfig.communication) {
            Communication.Local -> {
                val iniFile = requireNotNull(appConfig.iniFile) {
                    "INI file path is required for Local communication mode"
                }
                localDataModule(iniFile)
            }
            is Communication.Remote -> remoteDataModule(comm)
        }

    importAll(
        BaseAppModule,
        SystemModule,
        CommonDataModule,
        dataModule,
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
