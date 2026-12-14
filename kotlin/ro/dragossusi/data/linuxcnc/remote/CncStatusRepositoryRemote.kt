package ro.dragossusi.data.linuxcnc.remote

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import ro.dragossusi.proto.linuxcnc.CncStatus
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.ReadStatusRequest

/** Implementation for [CncStatusRepository]. */
class CncStatusRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub
) : CncStatusRepository {

    private val logger = KotlinLogging.logger("CncStatusRepositoryRemote")

    private val grpcStatusFlow = flow {
        val request = ReadStatusRequest.getDefaultInstance()
        while (true) {
            try {
                val status = linuxCncGrpc.readStatus(request)
                emit(status)
            } catch (e: Exception) {
                logger.error(e) { "Failed reading status" }
            }
            delay(100L)
        }
    }

    override val cncStatusFlow: Flow<CncStatus> = grpcStatusFlow
}
