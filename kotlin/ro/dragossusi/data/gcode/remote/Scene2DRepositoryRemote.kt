package ro.dragossusi.data.gcode.remote

import io.grpc.StatusException
import kotlinx.coroutines.CancellationException
import mu.KotlinLogging
import kotlinx.io.files.Path
import ro.dragossusi.data.gcode.api.Scene2DRepository
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.PreviewGCodeRequest
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import ro.dragossusi.proto.linuxcnc.preview.Plane
import ro.dragossusi.proto.linuxcnc.preview.Scene2D

/** Remote gRPC implementation of [Scene2DRepository] backed by `linuxcnc-grpc` `PreviewGCode`. */
class Scene2DRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
) : Scene2DRepository {

    override suspend fun previewFile(
        file: Path,
        plane: Plane,
        applyActiveOffsets: Boolean,
    ): Scene2D {
        val request = PreviewGCodeRequest.newBuilder()
            .setFilePath(file.toString())
            .setPlane(plane)
            .setApplyActiveOffsets(applyActiveOffsets)
            .build()
        return executePreview(request, plane)
    }

    override suspend fun previewContent(
        gcodeContent: String,
        plane: Plane,
        applyActiveOffsets: Boolean,
    ): Scene2D {
        val request = PreviewGCodeRequest.newBuilder()
            .setGcodeContent(gcodeContent)
            .setPlane(plane)
            .setApplyActiveOffsets(applyActiveOffsets)
            .build()
        return executePreview(request, plane)
    }

    private suspend fun executePreview(
        request: PreviewGCodeRequest,
        plane: Plane,
    ): Scene2D {
        return try {
            linuxCncGrpc.previewGCode(request)
        } catch (e: CancellationException) {
            throw e
        } catch (e: StatusException) {
            LOG.error(e) { "PreviewGCode gRPC failed: ${e.status}" }
            Scene2D.newBuilder()
                .setPlane(plane)
                .addDiagnostics(
                    ParseDiagnostic.newBuilder()
                        .setIsError(true)
                        .setMessage("PreviewGCode failed: ${e.status.description ?: e.status.code}")
                )
                .build()
        } catch (e: Exception) {
            LOG.error(e) { "PreviewGCode failed" }
            Scene2D.newBuilder()
                .setPlane(plane)
                .addDiagnostics(
                    ParseDiagnostic.newBuilder()
                        .setIsError(true)
                        .setMessage("PreviewGCode failed: ${e.message ?: e::class.simpleName}")
                )
                .build()
        }
    }

    companion object {
        private val LOG = KotlinLogging.logger("Scene2DRepositoryRemote")
    }
}
