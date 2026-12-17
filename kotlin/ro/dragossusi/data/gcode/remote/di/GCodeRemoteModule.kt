package ro.dragossusi.data.gcode.remote.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.data.gcode.api.Scene2DRepository
import ro.dragossusi.data.gcode.remote.Scene2DRepositoryRemote

val GCodeRemoteModule = DI.Module("gcode_remote") {
    bindSingleton<Scene2DRepository> { Scene2DRepositoryRemote(instance()) }
}
