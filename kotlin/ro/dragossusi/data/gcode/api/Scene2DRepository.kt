package ro.dragossusi.data.gcode.api

import kotlinx.io.files.Path
import ro.dragossusi.proto.linuxcnc.preview.Plane
import ro.dragossusi.proto.linuxcnc.preview.Scene2D

/** Repository that produces a 2D toolpath scene ([Scene2D]) from a G-code file or raw program text. */
interface Scene2DRepository {
    suspend fun previewFile(
        file: Path,
        plane: Plane = Plane.PLANE_XZ,
        applyActiveOffsets: Boolean = false,
    ): Scene2D

    suspend fun previewContent(
        gcodeContent: String,
        plane: Plane = Plane.PLANE_XZ,
        applyActiveOffsets: Boolean = false,
    ): Scene2D
}
