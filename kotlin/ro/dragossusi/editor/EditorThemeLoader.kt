package ro.dragossusi.editor

import kotlinx.io.files.Path

interface EditorThemeLoader {
    suspend fun load(file: Path): EditorTheme?
    suspend fun export(file: Path, theme: EditorTheme)
}