package com.mindovercnc.linuxcnc.settings.remote.di

import ro.dragossusi.data.settings.api.SettingsRepository
import com.mindovercnc.linuxcnc.settings.remote.SettingsRepositoryRemote
import org.kodein.di.DI
import org.kodein.di.bindProvider

val SettingsRemoteModule = DI.Module("settings_remote") {
    bindProvider<SettingsRepository> { SettingsRepositoryRemote() }
}