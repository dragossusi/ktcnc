package com.mindovercnc.linuxcnc.domain

import com.mindovercnc.linuxcnc.actor.PathActor
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import kotlinx.io.files.Path
import ro.dragossusi.data.gcode.api.Scene2DRepository
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.proto.linuxcnc.preview.Plane

class GCodeUseCase(
    private val ioDispatcher: IoDispatcher,
    private val scene2DRepository: Scene2DRepository? = null,
) {

    suspend fun getPathActor(file: Path, plane: Plane = Plane.PLANE_XZ): PathActor =
        withContext(ioDispatcher.dispatcher) {
            val repo = scene2DRepository
            if (repo != null) {
                PathActor.fromScene2D(repo.previewFile(file, plane))
            } else {
                LOG.warn { "No Scene2DRepository configured; returning empty PathActor for $file" }
                PathActor()
            }
        }

    suspend fun previewContent(gcodeContent: String, plane: Plane = Plane.PLANE_XZ): PathActor =
        withContext(ioDispatcher.dispatcher) {
            val repo = scene2DRepository
            if (repo != null) {
                PathActor.fromScene2D(repo.previewContent(gcodeContent, plane))
            } else {
                LOG.warn { "No Scene2DRepository configured; returning empty PathActor for inline preview" }
                PathActor()
            }
        }

    companion object {
        private val LOG = KotlinLogging.logger("GCodeUseCase")
    }
}
