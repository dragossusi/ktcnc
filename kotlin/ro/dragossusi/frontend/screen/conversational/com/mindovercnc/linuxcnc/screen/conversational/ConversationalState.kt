package com.mindovercnc.linuxcnc.screen.conversational

import com.mindovercnc.linuxcnc.canvas.Camera2D
import com.mindovercnc.linuxcnc.domain.model.PathUiState
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic

private const val DEFAULT_SAMPLE_GCODE = """G18 G21 G90 G8
G0 X20 Z2
G1 Z-25 F150
G2 X15 Z-30 I-5 K0
G1 X22
G0 Z5
M2
"""

data class ConversationalState(
    val gcodeText: String = DEFAULT_SAMPLE_GCODE,
    val pathUiState: PathUiState = PathUiState(),
    val camera: Camera2D = Camera2D(),
    val diagnostics: List<ParseDiagnostic> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
