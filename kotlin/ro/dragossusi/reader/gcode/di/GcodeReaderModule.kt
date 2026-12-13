package ro.dragossusi.reader.gcode.di

import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.instance
import ro.dragossusi.reader.gcode.GcodeParser
import ro.dragossusi.reader.gcode.GcodeReader
import ro.dragossusi.reader.gcode.impl.GcodeParserImpl
import ro.dragossusi.reader.gcode.impl.GcodeReaderImpl

val GcodeReaderModule = DI.Module("gcode_reader") {
    bindProvider<GcodeParser> { GcodeParserImpl() }
    bindProvider<GcodeReader> { GcodeReaderImpl(instance()) }
}
