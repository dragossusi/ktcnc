package ro.dragossusi.data.linuxcnc.api

import kotlinx.io.files.Path
import kotlin.jvm.JvmInline

@JvmInline
value class IniFilePath(val file: Path)

@JvmInline
value class VarFilePath(val file: Path)

@JvmInline
value class ToolFilePath(val file: Path)