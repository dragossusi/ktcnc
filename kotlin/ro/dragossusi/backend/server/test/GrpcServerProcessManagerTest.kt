package ro.dragossusi.ktcnc.server.grpc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class GrpcServerProcessManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `fromArgsAndEnv parses CLI flags and env defaults`() {
        val config = GrpcServerConfig.fromArgsAndEnv(
            args = arrayOf("--mock", "--grpc-port=50052", "--grpc-host=127.0.0.1"),
            env = mapOf("KTCNC_INI_FILE" to "/tmp/lathe.ini"),
            userHome = tempFolder.root.absolutePath,
        )
        assertTrue(config.enabled)
        assertTrue(config.mock)
        assertEquals("127.0.0.1", config.host)
        assertEquals(50052, config.port)
        assertEquals("/tmp/lathe.ini", config.iniFile)
    }

    @Test
    fun `no-grpc flag disables managed startup`() {
        val config = GrpcServerConfig.fromArgsAndEnv(
            args = arrayOf("--no-grpc"),
            env = emptyMap(),
            userHome = tempFolder.root.absolutePath,
        )
        assertFalse(config.enabled)
        val manager = GrpcServerProcessManager(config)
        assertFalse(manager.start())
    }

    @Test
    fun `buildCommand includes rip-environment and flags when configured`() {
        val fakeRip = tempFolder.newFile("rip-environment").apply { setExecutable(true) }
        val fakeBin = tempFolder.newFile("server").apply { setExecutable(true) }
        val config = GrpcServerConfig(
            host = "0.0.0.0",
            port = 50051,
            mock = true,
            iniFile = "/etc/lathe.ini",
            linuxcncPythonPath = "/opt/linuxcnc/lib/python",
            ripEnvironmentScript = fakeRip.absolutePath,
        )

        val cmd = GrpcServerProcessManager.buildCommand(fakeBin, config)
        assertEquals(
            listOf(
                fakeRip.absolutePath,
                fakeBin.absolutePath,
                "--host", "0.0.0.0",
                "--port", "50051",
                "--max-workers", "32",
                "--mock",
                "--ini-file", "/etc/lathe.ini",
                "--linuxcnc-python-path", "/opt/linuxcnc/lib/python",
            ),
            cmd,
        )
    }

    @Test
    fun `resolveServerBinary finds binary inside RUNFILES_DIR`() {
        val runfiles = tempFolder.newFolder("runfiles")
        val pyDir = File(runfiles, "linuxcnc-grpc+/python").apply { mkdirs() }
        val bin = File(pyDir, "server").apply {
            writeText("#!/bin/sh\nexit 0\n")
            setExecutable(true)
        }

        val manager = GrpcServerProcessManager(GrpcServerConfig())
        val resolved = manager.resolveServerBinary(
            env = mapOf("RUNFILES_DIR" to runfiles.absolutePath),
            workingDir = tempFolder.root,
        )
        assertNotNull(resolved)
        assertEquals(bin.canonicalFile, resolved)
    }

    @Test
    fun `start and stop manage child process lifecycle cleanly`() {
        val script = tempFolder.newFile("fake-grpc.sh").apply {
            writeText("#!/bin/sh\nsleep 30\n")
            setExecutable(true)
        }
        val manager = GrpcServerProcessManager(
            GrpcServerConfig(
                enabled = true,
                serverBinaryOverride = script.absolutePath,
                ripEnvironmentScript = null,
            )
        )

        assertTrue(manager.start())
        assertTrue(manager.isRunning())
        manager.stop()
        assertFalse(manager.isRunning())
    }
}
