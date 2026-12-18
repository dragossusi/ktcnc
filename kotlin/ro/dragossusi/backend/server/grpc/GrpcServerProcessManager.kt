package ro.dragossusi.ktcnc.server.grpc

import mu.KotlinLogging
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

data class GrpcServerConfig(
    val enabled: Boolean = true,
    val host: String = "0.0.0.0",
    val port: Int = 50051,
    val maxWorkers: Int = 32,
    val mock: Boolean = false,
    val iniFile: String? = null,
    val linuxcncPythonPath: String? = null,
    val ripEnvironmentScript: String? = null,
    val serverBinaryOverride: String? = null,
) {
    companion object {
        fun fromArgsAndEnv(
            args: Array<String>,
            env: Map<String, String> = System.getenv(),
            userHome: String = System.getProperty("user.home").orEmpty(),
        ): GrpcServerConfig {
            val enabled =
                if (args.contains("--no-grpc")) {
                    false
                } else {
                    env["KTCNC_GRPC_ENABLED"]?.lowercase()?.let { it != "false" && it != "0" } ?: true
                }
            val mock =
                args.contains("--mock") ||
                    (env["KTCNC_GRPC_MOCK"]?.lowercase()?.let { it == "true" || it == "1" } ?: false)
            val host =
                args.firstNotNullOfOrNull { it.removePrefix("--grpc-host=").takeIf { v -> v != it } }
                    ?: env["KTCNC_GRPC_HOST"]?.takeIf { it.isNotBlank() }
                    ?: "0.0.0.0"
            val port =
                args.firstNotNullOfOrNull {
                    it.removePrefix("--grpc-port=").takeIf { v -> v != it }?.toIntOrNull()
                }
                    ?: env["KTCNC_GRPC_PORT"]?.toIntOrNull()
                    ?: 50051
            val maxWorkers =
                args.firstNotNullOfOrNull {
                    it.removePrefix("--grpc-max-workers=").takeIf { v -> v != it }?.toIntOrNull()
                }
                    ?: env["KTCNC_GRPC_MAX_WORKERS"]?.toIntOrNull()
                    ?: 32
            val iniFile = env["KTCNC_INI_FILE"]?.takeIf { it.isNotBlank() }
            val pythonPath =
                env["KTCNC_LINUXCNC_PYTHON_PATH"]?.takeIf { it.isNotBlank() }
                    ?: env["LINUXCNC_PYTHON_PATH"]?.takeIf { it.isNotBlank() }

            val defaultRip =
                if (userHome.isNotBlank()) File(userHome, "Apps/linuxcnc/scripts/rip-environment")
                else null
            val ripScript =
                env["KTCNC_LINUXCNC_RIP"]?.takeIf { it.isNotBlank() }
                    ?: defaultRip?.takeIf { it.isFile && it.canExecute() }?.absolutePath

            val binaryOverride = env["KTCNC_GRPC_SERVER_BIN"]?.takeIf { it.isNotBlank() }

            return GrpcServerConfig(
                enabled = enabled,
                host = host,
                port = port,
                maxWorkers = maxWorkers,
                mock = mock,
                iniFile = iniFile,
                linuxcncPythonPath = pythonPath,
                ripEnvironmentScript = ripScript,
                serverBinaryOverride = binaryOverride,
            )
        }
    }
}

/**
 * Manages the lifecycle of the bundled `linuxcnc-grpc` child process inside `ktcnc-server`.
 */
class GrpcServerProcessManager(
    private val config: GrpcServerConfig,
) {
    @Volatile
    private var process: Process? = null
    @Volatile
    private var stopped: Boolean = false
    private var shutdownHook: Thread? = null

    fun start(): Boolean {
        if (!config.enabled) {
            LOG.info { "Managed linuxcnc-grpc startup is disabled (KTCNC_GRPC_ENABLED=false / --no-grpc)." }
            return false
        }

        val binary = resolveServerBinary()
        if (binary == null) {
            LOG.error {
                "Could not locate linuxcnc-grpc server binary in Bazel runfiles or KTCNC_GRPC_SERVER_BIN. " +
                    "gRPC server will not be started."
            }
            return false
        }

        stopped = false
        val command = buildCommand(binary, config)
        spawnChild(command)

        val hook = Thread({ stop() }, "linuxcnc-grpc-shutdown")
        shutdownHook = hook
        runCatching { Runtime.getRuntime().addShutdownHook(hook) }
        return true
    }

    private fun spawnChild(command: List<String>, restartDelayMs: Long = 1_000L) {
        if (stopped) return
        LOG.info { "Starting linuxcnc-grpc: ${command.joinToString(" ")}" }

        val proc = ProcessBuilder(command)
            .redirectErrorStream(true)
            .start()
        process = proc

        thread(name = "linuxcnc-grpc-logs", isDaemon = true) {
            val startedAt = System.currentTimeMillis()
            proc.inputStream.bufferedReader().useLines { lines ->
                lines.forEach { line -> LOG.info { "[linuxcnc-grpc] $line" } }
            }
            val code = runCatching { proc.waitFor() }.getOrNull()
            LOG.info { "linuxcnc-grpc process exited with code $code" }
            if (!stopped) {
                val uptimeMs = System.currentTimeMillis() - startedAt
                val nextDelay = if (uptimeMs > 10_000L) 1_000L else (restartDelayMs * 2).coerceAtMost(5_000L)
                LOG.warn { "linuxcnc-grpc exited unexpectedly; restarting in ${restartDelayMs}ms..." }
                runCatching { Thread.sleep(restartDelayMs) }
                if (!stopped) {
                    spawnChild(command, nextDelay)
                }
            }
        }
    }

    fun stop() {
        stopped = true
        val proc = process ?: return
        process = null
        shutdownHook?.let { hook ->
            shutdownHook = null
            runCatching { Runtime.getRuntime().removeShutdownHook(hook) }
        }
        if (!proc.isAlive) return
        LOG.info { "Stopping managed linuxcnc-grpc process (pid=${proc.pid()})..." }
        proc.destroy()
        if (!proc.waitFor(5, TimeUnit.SECONDS)) {
            LOG.warn { "linuxcnc-grpc did not exit within 5s; forcing termination." }
            proc.destroyForcibly()
        }
    }

    fun isRunning(): Boolean = process?.isAlive == true

    fun resolveServerBinary(
        env: Map<String, String> = System.getenv(),
        workingDir: File = File("."),
    ): File? {
        config.serverBinaryOverride?.let { overridePath ->
            val f = File(overridePath)
            if (f.isFile && f.canExecute()) return f
        }

        val runfilesDirs = buildList {
            env["RUNFILES_DIR"]?.takeIf { it.isNotBlank() }?.let { add(File(it)) }
            env["JAVA_RUNFILES"]?.takeIf { it.isNotBlank() }?.let { add(File(it)) }
            add(workingDir)
            workingDir.parentFile?.let { add(it) }
        }

        val relativeCandidates = listOf(
            "linuxcnc-grpc+/python/server",
            "linuxcnc_grpc/python/server",
            "../linuxcnc-grpc+/python/server",
            "../linuxcnc_grpc/python/server",
        )

        for (base in runfilesDirs) {
            for (rel in relativeCandidates) {
                val candidate = File(base, rel)
                if (candidate.isFile && candidate.canExecute()) {
                    return candidate.canonicalFile
                }
            }
        }
        return null
    }

    companion object {
        private val LOG = KotlinLogging.logger("GrpcServerProcessManager")

        fun buildCommand(binary: File, config: GrpcServerConfig): List<String> = buildList {
            val rip = config.ripEnvironmentScript?.takeIf { it.isNotBlank() && File(it).canExecute() }
            if (rip != null) {
                add(rip)
            }
            add(binary.absolutePath)
            add("--host")
            add(config.host)
            add("--port")
            add(config.port.toString())
            add("--max-workers")
            add(config.maxWorkers.toString())
            if (config.mock) {
                add("--mock")
            }
            config.iniFile?.takeIf { it.isNotBlank() }?.let {
                add("--ini-file")
                add(it)
            }
            config.linuxcncPythonPath?.takeIf { it.isNotBlank() }?.let {
                add("--linuxcnc-python-path")
                add(it)
            }
        }
    }
}
