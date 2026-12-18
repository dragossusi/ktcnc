package ro.dragossusi.editor

import kotlinx.io.files.Path

/** Loads an editor from a [Path]. */
interface EditorLoader {
    fun loadEditor(path: Path): Editor
}