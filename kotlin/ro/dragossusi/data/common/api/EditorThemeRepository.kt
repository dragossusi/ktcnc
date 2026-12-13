package ro.dragossusi.data.common.api

import ro.dragossusi.editor.EditorTheme
import ro.dragossusi.editor.EditorThemeVariant

/** Repository for [EditorThemeVariant]. */
interface EditorThemeRepository {
  suspend fun getEditorTheme(): EditorTheme?
}
