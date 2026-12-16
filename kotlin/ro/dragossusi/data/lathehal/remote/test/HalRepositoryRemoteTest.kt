package ro.dragossusi.data.lathehal.remote

import io.grpc.ManagedChannel
import io.grpc.Server
import io.grpc.inprocess.InProcessChannelBuilder
import io.grpc.inprocess.InProcessServerBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ro.dragossusi.data.lathehal.api.model.JoystickStatus
import ro.dragossusi.proto.linuxcnc.CreateComponentRequest
import ro.dragossusi.proto.linuxcnc.CreatePinRequest
import ro.dragossusi.proto.linuxcnc.GetPinsRequest
import ro.dragossusi.proto.linuxcnc.GetPinsResponse
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.ReadyComponentRequest
import ro.dragossusi.proto.linuxcnc.hal.HalComponent
import ro.dragossusi.proto.linuxcnc.hal.HalPin
import ro.dragossusi.proto.linuxcnc.hal.HalPinValue

class HalRepositoryRemoteTest {
    private lateinit var server: Server
    private lateinit var channel: ManagedChannel
    private lateinit var fakeService: FakeHalLinuxCncService

    private class FakeHalLinuxCncService : LinuxCncGrpcKt.LinuxCncCoroutineImplBase() {
        val createdComponents = mutableListOf<String>()
        val createdPins = mutableListOf<CreatePinRequest>()
        val readyComponents = mutableListOf<String>()
        val pinValues = mutableMapOf<String, HalPinValue>()

        override suspend fun getPins(request: GetPinsRequest): GetPinsResponse {
            val builder = GetPinsResponse.newBuilder()
            pinValues.forEach { (name, value) ->
                builder.addPins(
                    HalPin.newBuilder()
                        .setComponentName(request.componentName)
                        .setName(name)
                        .setValue(value)
                )
            }
            return builder.build()
        }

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

    @Test
    fun `batched GetPins snapshot drives joystick and spindle speed flows`() = runTest {
        fakeService.pinValues["weiler-e30.joystick-x-plus"] =
            HalPinValue.newBuilder().setBitValue(true).build()
        fakeService.pinValues["weiler-e30.joystick-rapid"] =
            HalPinValue.newBuilder().setBitValue(true).build()
        fakeService.pinValues["weiler-e30.spindle.actual-rpm"] =
            HalPinValue.newBuilder().setFloatValue(1250.0).build()

        val stub = LinuxCncGrpcKt.LinuxCncCoroutineStub(channel)
        val repo = HalRepositoryRemote(stub, refreshRateMs = 10L)

        assertEquals(
            JoystickStatus(JoystickStatus.Position.XPlus, isRapid = true),
            repo.getJoystickStatus().first(),
        )
        assertEquals(1250.0f, repo.actualSpindleSpeed().first(), 0.01f)
    }
}
