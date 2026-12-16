package com.mindovercnc.linuxcnc.domain

import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import com.mindovercnc.linuxcnc.domain.model.ActiveCode
import ro.dragossusi.format.stripZeros
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ActiveCodesUseCase(
    private val statusRepository: CncStatusRepository,
) {
    fun getActiveCodes(): Flow<List<ActiveCode>> {
        return statusRepository.cncStatusFlow
            .map { it.taskStatus.activeCodes }
            .map { activeCodes ->
                val result = mutableListOf<ActiveCode>()
                result.addAll(
                    activeCodes.gCodesList.sorted().map {
                        val code = it / 10f
                        ActiveCode(
                            value = code,
                            stringRepresentation = "G${code.stripZeros()}",
                            type = ActiveCode.Type.GCode
                        )
                    }
                )
                result.addAll(
                    activeCodes.mCodesList.sorted().map {
                        val code = it.toFloat()
                        ActiveCode(
                            value = code,
                            stringRepresentation = "M${code.stripZeros()}",
                            type = ActiveCode.Type.MCode
                        )
                    }
                )
                result
            }
    }

    fun getCodeDescription(code: ActiveCode): String {
        return "Description: $code"
    }
}
