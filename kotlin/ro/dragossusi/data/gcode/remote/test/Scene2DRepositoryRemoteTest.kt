package ro.dragossusi.data.gcode.remote

import io.grpc.ManagedChannel
import io.grpc.Server
import io.grpc.Status
import io.grpc.StatusException
import io.grpc.inprocess.InProcessChannelBuilder
import io.grpc.inprocess.InProcessServerBuilder
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.PreviewGCodeRequest
import ro.dragossusi.proto.linuxcnc.preview.Bounds2D
import ro.dragossusi.proto.linuxcnc.preview.Line2D
import ro.dragossusi.proto.linuxcnc.preview.MoveType
import ro.dragossusi.proto.linuxcnc.preview.PathPrimitive
import ro.dragossusi.proto.linuxcnc.preview.Plane
import ro.dragossusi.proto.linuxcnc.preview.Point2D
import ro.dragossusi.proto.linuxcnc.preview.Scene2D

class Scene2DRepositoryRemoteTest {
    private lateinit var server: Server
    private lateinit var channel: ManagedChannel
    private lateinit var fakeService: FakePreviewService

    private class FakePreviewService : LinuxCncGrpcKt.LinuxCncCoroutineImplBase() {
        var lastRequest: PreviewGCodeRequest? = null
        var failWithUnavailable = false

        override suspend fun previewGCode(request: PreviewGCodeRequest): Scene2D {
            lastRequest = request
            if (failWithUnavailable) {
                throw StatusException(Status.UNAVAILABLE.withDescription("server down"))
            }
            return Scene2D.newBuilder()
                .setPlane(request.plane)
                .setBounds(
                    Bounds2D.newBuilder()
                        .setMinX(0.0).setMaxX(10.0)
                        .setMinY(-20.0).setMaxY(5.0)
                )
                .addPrimitives(
                    PathPrimitive.newBuilder()
                        .setLineNumber(1)
                        .setMoveType(MoveType.MOVE_TYPE_FEED)
                        .setLine(
                            Line2D.newBuilder()
                                .setStart(Point2D.newBuilder().setX(0.0).setY(5.0))
                                .setEnd(Point2D.newBuilder().setX(10.0).setY(-20.0))
                        )
                )
                .build()
        }
    }

    @Before
    fun setUp() {
        fakeService = FakePreviewService()
        val serverName = InProcessServerBuilder.generateName()
        server = InProcessServerBuilder.forName(serverName)
            .directExecutor()
            .addService(fakeService)
            .build()
            .start()
        channel = InProcessChannelBuilder.forName(serverName)
            .directExecutor()
            .build()
    }

    @After
    fun tearDown() {
        channel.shutdownNow()
        server.shutdownNow()
    }

    @Test
    fun `previewFile and previewContent return Scene2D and handle gRPC errors gracefully`() = runTest {
        val stub = LinuxCncGrpcKt.LinuxCncCoroutineStub(channel)
        val repo = Scene2DRepositoryRemote(stub)

        val fileScene = repo.previewFile("/nc/part.ngc".toPath())
        assertEquals("/nc/part.ngc", fakeService.lastRequest?.filePath)
        assertEquals(Plane.PLANE_XZ, fileScene.plane)
        assertEquals(1, fileScene.primitivesCount)

        val contentScene = repo.previewContent("G0 X10 Z5\n", plane = Plane.PLANE_XY)
        assertEquals("G0 X10 Z5\n", fakeService.lastRequest?.gcodeContent)
        assertEquals(Plane.PLANE_XY, contentScene.plane)

        fakeService.failWithUnavailable = true
        val errScene = repo.previewFile("/nc/part.ngc".toPath())
        assertEquals(0, errScene.primitivesCount)
        assertEquals(1, errScene.diagnosticsCount)
        assertTrue(errScene.diagnosticsList[0].isError)
    }
}
