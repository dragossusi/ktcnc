package ro.dragossusi.editor.type

import kotlinx.io.files.Path

interface EditorFileTypeHandler {
  fun getFileType(path: Path): EditorFileType
}
