package ro.dragossusi.data.gcode.local.di

import ro.dragossusi.data.gcode.api.GCodeInterpreterRepository
import ro.dragossusi.data.gcode.local.GCodeInterpreterRepositoryLocal
import ro.dragossusi.data.gcode.local.ProcessGcodeReader
import ro.dragossusi.reader.gcode.di.GcodeReaderModule
import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance

val GCodeLocalModule =
    DI.Module("gcode_local") {
        import(GcodeReaderModule)
        bindSingleton { ProcessGcodeReader(instance(), instance(), instance(), instance(), instance()) }
        bindSingleton<GCodeInterpreterRepository> { GCodeInterpreterRepositoryLocal(instance()) }
    }
