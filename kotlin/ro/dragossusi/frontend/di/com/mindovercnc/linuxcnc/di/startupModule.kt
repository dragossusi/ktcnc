package com.mindovercnc.linuxcnc.di

import ro.dragossusi.data.linuxcnc.api.IniFilePath
import kotlinx.io.files.Path
import org.kodein.di.DI
import org.kodein.di.bindSingleton

fun startupModule(iniFilePath: Path) =
    DI.Module("startup") { bindSingleton<IniFilePath> { IniFilePath(iniFilePath) } }
