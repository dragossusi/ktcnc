package ro.dragossusi.data.settings.local.di

import ro.dragossusi.data.settings.api.SettingsRepository
import ro.dragossusi.data.settings.local.SettingsRepositoryLocal
import org.kodein.di.DI
import org.kodein.di.bindSingleton
import java.util.prefs.Preferences

val SettingsLocalModule = DI.Module("settings_local") {
    bindSingleton<SettingsRepository> { SettingsRepositoryLocal(Preferences.userRoot()) }
}