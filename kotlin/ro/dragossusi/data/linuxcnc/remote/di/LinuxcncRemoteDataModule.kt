package ro.dragossusi.data.linuxcnc.remote.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.data.linuxcnc.api.*
import ro.dragossusi.data.linuxcnc.remote.*

val LinuxcncRemoteDataModule = DI.Module("linuxcnc_remote_data") {
    bindSingleton<SystemMessageRepository> {
        SystemMessageRepositoryRemote(instance(), instance())
    }
    bindSingleton<IniFileRepository> { IniFileRepositoryRemote(instance()) }

    bindSingleton<CncCommandRepository> {
        CncCommandRepositoryRemote(instance())
    }
    bindSingleton<CncStatusRepository> {
        CncStatusRepositoryRemote(instance())
    }

    bindSingleton<LinuxCncToolsRepository> { LinuxCncToolsRepositoryRemote() }
    bindSingleton<VarFileRepository> { VarFileRepositoryRemote() }
    bindSingleton { FileSystemRepositoryRemote(instance(), instance()) }
    bindSingleton<FileSystemRepository> { instance<FileSystemRepositoryRemote>() }
}
