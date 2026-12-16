package com.mindovercnc.linuxcnc.domain.editor

import ro.dragossusi.editor.EditorTheme
import ro.dragossusi.data.common.api.EditorThemeRepository
import editor.theme.DefaultEditorTheme

class EditorThemeUseCase(private val editorThemeRepository: EditorThemeRepository) {

  suspend fun getEditorTheme(): EditorTheme {
    return editorThemeRepository.getEditorTheme() ?: DefaultEditorTheme.theme
  }
}
