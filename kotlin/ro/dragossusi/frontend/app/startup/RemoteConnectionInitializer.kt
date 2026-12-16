package ro.dragossusi.frontend.app.startup

import mu.KotlinLogging
import ro.dragossusi.initializer.InitializerStep
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.ReadStatusRequest
import java.util.concurrent.TimeUnit

class RemoteConnectionInitializer(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
) : InitializerStep {
    override suspend fun initialise() {
        LOG.info { "Verifying gRPC connection to linuxcnc-grpc" }
        linuxCncGrpc
            .withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readStatus(ReadStatusRequest.getDefaultInstance())
        LOG.info { "gRPC connection verified" }
    }

    companion object {
        private const val TIMEOUT_SECONDS = 5L
        private val LOG = KotlinLogging.logger("RemoteConnectionInitializer")
    }
}
