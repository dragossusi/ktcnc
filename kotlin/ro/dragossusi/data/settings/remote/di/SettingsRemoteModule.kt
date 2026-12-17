package ro.dragossusi.data.settings.remote.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.data.settings.api.SettingsRepository
import ro.dragossusi.data.settings.remote.SettingsRepositoryRemote
import ro.dragossusi.data.settings.remote.SettingsRpcClient

val SettingsRemoteModule = DI.Module("settings_remote") {
    bindSingleton { SettingsRpcClient(instance(), instance()) }
    bindSingleton<SettingsRepository> { SettingsRepositoryRemote(instance(), instance()) }
}
