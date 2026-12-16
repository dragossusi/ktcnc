package ro.dragossusi.data.lathehal.remote

import io.grpc.ManagedChannel
import io.grpc.Server
import io.grpc.inprocess.InProcessChannelBuilder
import io.grpc.inprocess.InProcessServerBuilder
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ro.dragossusi.proto.linuxcnc.CreateComponentRequest
import ro.dragossusi.proto.linuxcnc.CreatePinRequest
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.ReadyComponentRequest
import ro.dragossusi.proto.linuxcnc.hal.HalComponent
import ro.dragossusi.proto.linuxcnc.hal.HalPin

class HalRepositoryRemoteTest {
    private lateinit var server: Server
    private lateinit var channel: ManagedChannel
    private lateinit var fakeService: FakeHalLinuxCncService

    private class FakeHalLinuxCncService : LinuxCncGrpcKt.LinuxCncCoroutineImplBase() {
        val createdComponents = mutableListOf<String>()
        val createdPins = mutableListOf<CreatePinRequest>()
        val readyComponents = mutableListOf<String>()

        override suspend fun createComponent(request: CreateComponentRequest): HalComponent {
            createdComponents.add(request.name)
            return HalComponent.newBuilder()
                .setName(request.name)
                .setReady(false)
                .build()
        }

        override suspend fun createPin(request: CreatePinRequest): HalPin {
            createdPins.add(request)
            return HalPin.newBuilder()
                .setComponentName(request.componentName)
                .setName(request.name)
                .setType(request.type)
                .setDir(request.dir)
                .build()
        }

        override suspend fun readyComponent(request: ReadyComponentRequest): HalComponent {
            readyComponents.add(request.name)
            return HalComponent.newBuilder()
                .setName(request.name)
                .setReady(true)
                .build()
        }
    }

    @Before
    fun setUp() {
        fakeService = FakeHalLinuxCncService()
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
    fun `constructor does not make gRPC calls and initialize creates component pins and readies`() = runTest {
        val stub = LinuxCncGrpcKt.LinuxCncCoroutineStub(channel)
        val repo = HalRepositoryRemote(stub)

        assertTrue(fakeService.createdComponents.isEmpty())
        assertTrue(fakeService.createdPins.isEmpty())
        assertTrue(fakeService.readyComponents.isEmpty())

        repo.initialize()

        assertEquals(listOf("weiler-e30"), fakeService.createdComponents)
        assertEquals(20, fakeService.createdPins.size)
        assertEquals(listOf("weiler-e30"), fakeService.readyComponents)

        // Calling initialize a second time is a no-op
        repo.initialize()
        assertEquals(1, fakeService.createdComponents.size)
        assertFalse(fakeService.createdPins.size > 20)
    }
}
