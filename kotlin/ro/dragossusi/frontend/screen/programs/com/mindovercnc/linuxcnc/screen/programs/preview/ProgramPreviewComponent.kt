package com.mindovercnc.linuxcnc.screen.programs.preview

import com.mindovercnc.linuxcnc.screen.AppScreenComponent
import kotlinx.io.files.Path

interface ProgramPreviewComponent : AppScreenComponent<ProgramPreviewState> {
    val path: Path
}
