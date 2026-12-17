package com.mindovercnc.linuxcnc.domain

import com.mindovercnc.linuxcnc.actor.PathActor
import com.mindovercnc.linuxcnc.actor.PathElement
import com.mindovercnc.linuxcnc.domain.gcode.GcodeCommandParseScope
import com.mindovercnc.linuxcnc.domain.gcode.GcodeCommandParser
import com.mindovercnc.linuxcnc.domain.gcode.impl.GcodeCommandParseScopeImpl
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import okio.Path
import ro.dragossusi.data.gcode.api.GCodeInterpreterRepository
import ro.dragossusi.data.gcode.api.Scene2DRepository
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.proto.linuxcnc.preview.Plane
import ro.dragossusi.reader.gcode.GCodeCommand

class GCodeUseCase(
    private val gCodeInterpreterRepository: GCodeInterpreterRepository? = null,
    private val ioDispatcher: IoDispatcher,
    private val parsers: Map<String, GcodeCommandParser>,
    private val scene2DRepository: Scene2DRepository? = null,
) {

    suspend fun getPathActor(file: Path, plane: Plane = Plane.PLANE_XZ): PathActor =
        withContext(ioDispatcher.dispatcher) {
            val repo = scene2DRepository
            if (repo != null) {
                PathActor.fromScene2D(repo.previewFile(file, plane))
            } else {
                PathActor(getPathElements(file))
            }
        }

    suspend fun previewContent(gcodeContent: String, plane: Plane = Plane.PLANE_XZ): PathActor =
        withContext(ioDispatcher.dispatcher) {
            val repo = scene2DRepository
            if (repo != null) {
                PathActor.fromScene2D(repo.previewContent(gcodeContent, plane))
            } else {
                PathActor()
            }
        }

    suspend fun getPathElements(file: Path): List<PathElement> =
        withContext(ioDispatcher.dispatcher) {
            val interpreter = gCodeInterpreterRepository ?: return@withContext emptyList()
            buildList {
                val scope = GcodeCommandParseScopeImpl()
                val commands = interpreter.parseFile(file)
                for (command in commands) {
                    val element = scope.getElement(command)
                    if (element != null) add(element)
                }
            }
        }

    private fun GcodeCommandParseScope.getElement(command: GCodeCommand): PathElement? {
        val parser = parsers[command.name]
        return if (parser == null) {
            LOG.warn { "No gcode command parsers for ${command.name}" }
            null
        } else {
            with(parser) { parse(command) }
        }
    }

    companion object {
        private val LOG = KotlinLogging.logger("GCodeUseCase")
    }
}
