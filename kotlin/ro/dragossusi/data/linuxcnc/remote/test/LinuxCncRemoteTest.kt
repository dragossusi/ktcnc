package ro.dragossusi.data.linuxcnc.remote

import io.grpc.ManagedChannel
import io.grpc.Server
import io.grpc.Status
import io.grpc.StatusException
import io.grpc.inprocess.InProcessChannelBuilder
import io.grpc.inprocess.InProcessServerBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ro.dragossusi.dispatcher.NewSingleThreadDispatcher
import ro.dragossusi.proto.linuxcnc.*
import ro.dragossusi.proto.linuxcnc.status.CommandResult
import ro.dragossusi.proto.linuxcnc.status.SystemMessage
import ro.dragossusi.proto.linuxcnc.status.TaskMode
import ro.dragossusi.proto.linuxcnc.status.TaskStatus
import java.util.concurrent.atomic.AtomicInteger

class LinuxCncRemoteTest {
    private lateinit var server: Server
    private lateinit var channel: ManagedChannel
    private lateinit var fakeService: FakeLinuxCncService

    private class FakeLinuxCncService : LinuxCncGrpcKt.LinuxCncCoroutineImplBase() {
        val statusStreamAttempts = AtomicInteger(0)
        var failFirstStatusStream = false
        var mdiResult = CommandResult.COMMAND_RESULT_DONE
        var failMdiWithUnavailable = false
        val receivedTaskModes = mutableListOf<TaskMode>()

        override fun streamStatus(request: StreamStatusRequest): Flow<CncStatus> = flow {
            val attempt = statusStreamAttempts.incrementAndGet()
            if (failFirstStatusStream && attempt == 1) {
                throw StatusException(Status.UNAVAILABLE)
            }
            emit(
                CncStatus.newBuilder()
                    .setTaskStatus(TaskStatus.newBuilder().setTaskMode(TaskMode.TASK_MODE_MANUAL))
                    .build()
            )
            emit(
                CncStatus.newBuilder()
                    .setTaskStatus(TaskStatus.newBuilder().setTaskMode(TaskMode.TASK_MODE_MDI))
                    .build()
            )
        }

        override fun streamErrors(request: StreamErrorsRequest): Flow<SystemMessage> = flow {
            emit(SystemMessage.newBuilder().setMessage("Test operator message").build())
        }

        override suspend fun setTaskMode(request: SetTaskModeRequest): SendCommandResponse {
            receivedTaskModes.add(request.taskMode)
            return SendCommandResponse.newBuilder().setResult(CommandResult.COMMAND_RESULT_DONE).build()
        }

        override suspend fun sendMdiCommand(request: SendMdiCommandRequest): SendCommandResponse {
            if (failMdiWithUnavailable) {
                throw StatusException(Status.UNAVAILABLE)
            }
            return SendCommandResponse.newBuilder().setResult(mdiResult).build()
        }
    }

    @Before
    fun setUp() {
        fakeService = FakeLinuxCncService()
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
    fun `CncStatusRepositoryRemote streams status and reconnects after transient failure`() = runTest {
        fakeService.failFirstStatusStream = true
        val stub = LinuxCncGrpcKt.LinuxCncCoroutineStub(channel)
        val repo = CncStatusRepositoryRemote(
            linuxCncGrpc = stub,
            initialBackoffMs = 10L,
            maxBackoffMs = 20L,
        )

        val statuses = repo.cncStatusFlow.take(2).toList()

        assertEquals(2, statuses.size)
        assertEquals(TaskMode.TASK_MODE_MANUAL, statuses[0].taskStatus.taskMode)
        assertEquals(TaskMode.TASK_MODE_MDI, statuses[1].taskStatus.taskMode)
        assertTrue(fakeService.statusStreamAttempts.get() >= 2)
    }

    @Test
    fun `SystemMessageRepositoryRemote streams system messages`() = runTest {
        val stub = LinuxCncGrpcKt.LinuxCncCoroutineStub(channel)
        val repo = SystemMessageRepositoryRemote(
            linuxCncGrpc = stub,
            newSingleThreadDispatcher = NewSingleThreadDispatcher(Dispatchers.Default),
            initialBackoffMs = 10L,
            maxBackoffMs = 20L,
        )

        val message = repo.systemMessageFlow.first()

        assertEquals("Test operator message", message.message)
    }

    @Test
    fun `CncCommandRepositoryRemote handles success error and gRPC exceptions`() {
        val stub = LinuxCncGrpcKt.LinuxCncCoroutineStub(channel)
        val repo = CncCommandRepositoryRemote(stub)

        repo.setTaskMode(TaskMode.TASK_MODE_MDI)
        assertEquals(listOf(TaskMode.TASK_MODE_MDI), fakeService.receivedTaskModes)

        fakeService.mdiResult = CommandResult.COMMAND_RESULT_DONE
        assertTrue(repo.executeMdiCommand("G0 X10"))

        fakeService.mdiResult = CommandResult.COMMAND_RESULT_ERROR
        assertFalse(repo.executeMdiCommand("G0 X9999"))

        fakeService.failMdiWithUnavailable = true
        assertFalse(repo.executeMdiCommand("G0 X0"))
    }
}
