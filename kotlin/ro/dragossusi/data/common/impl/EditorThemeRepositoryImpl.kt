package ro.dragossusi.data.common.impl

import ro.dragossusi.editor.EditorTheme
import ro.dragossusi.editor.EditorThemeLoader
import ro.dragossusi.data.common.api.EditorThemeRepository
import okio.Path

/** Implementation for [EditorThemeRepository]. */
class EditorThemeRepositoryImpl(
    appDir: Path,
    private val editorThemeLoader: EditorThemeLoader
) : EditorThemeRepository {

    private val editorDir = appDir.div("editor")

    override suspend fun getEditorTheme(): EditorTheme? {
        return editorThemeLoader.load(editorDir.div("theme"))
    }
}
