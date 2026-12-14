package ro.dragossusi.data.settings.remote.di

import org.kodein.di.DI
import org.kodein.di.bindProvider
import ro.dragossusi.data.settings.api.SettingsRepository
import ro.dragossusi.data.settings.remote.SettingsRepositoryRemote

val SettingsRemoteModule = DI.Module("settings_remote") {
    bindProvider<SettingsRepository> { SettingsRepositoryRemote() }
}
