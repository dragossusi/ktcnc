package ro.dragossusi.data.linuxcnc.remote

import io.grpc.StatusException
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import okio.Path.Companion.toPath
import ro.dragossusi.data.linuxcnc.api.IniFileRepository
import ro.dragossusi.data.linuxcnc.api.model.G53AxisLimits
import ro.dragossusi.data.linuxcnc.api.model.IniFile
import ro.dragossusi.proto.linuxcnc.GetIniValueRequest
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt

/** Remote implementation for [IniFileRepository] backed by `GetIniValue` gRPC. */
class IniFileRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
) : IniFileRepository {

    private var cachedIniFile: IniFile? = null
    private var useCustomLimits: Boolean = false
    private var customLimits: G53AxisLimits? = null

    private val machineLimits: G53AxisLimits
        get() {
            val joints = getIniFile().joints
            return if (joints.size >= 2) {
                G53AxisLimits(
                    xMinLimit = joints[0].minLimit,
                    xMaxLimit = joints[0].maxLimit,
                    zMinLimit = joints[1].minLimit,
                    zMaxLimit = joints[1].maxLimit,
                )
            } else {
                G53AxisLimits()
            }
        }

    suspend fun initialize(): IniFile {
        return cachedIniFile ?: loadIniFile().also { cachedIniFile = it }
    }

    override fun getIniFile(): IniFile {
        return cachedIniFile ?: runBlocking { initialize() }
    }

    override fun getActiveLimits(): G53AxisLimits {
        return if (useCustomLimits) {
            customLimits ?: machineLimits
        } else {
            machineLimits
        }
    }

    override fun setCustomG53AxisLimits(g53AxisLimits: G53AxisLimits) {
        LOG.debug { "setCustomG53AxisLimits(): $g53AxisLimits" }
        val base = machineLimits
        customLimits = G53AxisLimits(
            xMinLimit = g53AxisLimits.xMinLimit ?: base.xMinLimit,
            xMaxLimit = g53AxisLimits.xMaxLimit ?: base.xMaxLimit,
            zMinLimit = g53AxisLimits.zMinLimit ?: base.zMinLimit,
            zMaxLimit = g53AxisLimits.zMaxLimit ?: base.zMaxLimit,
        )
    }

    override fun toggleCustomLimits() {
        useCustomLimits = !useCustomLimits
    }

    override fun isCustomLimitsActive(): Boolean = useCustomLimits

    private suspend fun loadIniFile(): IniFile {
        val programPrefix = getIniString("DISPLAY", "PROGRAM_PREFIX") ?: "."
        val parameterFile = getIniString("RS274NGC", "PARAMETER_FILE") ?: "."
        val subroutinePath = getIniString("RS274NGC", "SUBROUTINE_PATH") ?: ""
        val toolTable = getIniString("EMCIO", "TOOL_TABLE") ?: "."
        val joints = listOfNotNull(
            loadJointParameters("JOINT_0"),
            loadJointParameters("JOINT_1"),
        )
        return IniFile(
            subroutinePath = subroutinePath,
            programDir = programPrefix.toPath(),
            parameterFile = parameterFile.toPath(),
            toolTableFile = toolTable.toPath(),
            joints = joints,
        )
    }

    private suspend fun loadJointParameters(section: String): IniFile.JointParameters? {
        val minLimit = getIniDouble(section, "MIN_LIMIT") ?: return null
        val maxLimit = getIniDouble(section, "MAX_LIMIT") ?: return null
        val home = getIniDouble(section, "HOME") ?: 0.0
        val homeOffset = getIniDouble(section, "HOME_OFFSET") ?: 0.0
        return IniFile.JointParameters(
            minLimit = minLimit,
            maxLimit = maxLimit,
            home = home,
            homeOffset = homeOffset,
        )
    }

    private suspend fun getIniString(section: String, key: String): String? {
        val request = GetIniValueRequest.newBuilder()
            .setSection(section)
            .setKey(key)
            .build()
        return try {
            val response = linuxCncGrpc.getIniValue(request)
            if (response.found) response.value else null
        } catch (e: StatusException) {
            LOG.error(e) { "Failed to read INI [$section] $key: ${e.status}" }
            null
        }
    }

    private suspend fun getIniDouble(section: String, key: String): Double? {
        return getIniString(section, key)?.trim()?.toDoubleOrNull()
    }

    private companion object {
        val LOG = KotlinLogging.logger("IniFileRepositoryRemote")
    }
}
