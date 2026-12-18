package ro.dragossusi.editor.reader

import ro.dragossusi.editor.textlines.TextLines
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.files.Path

interface EditorReader {

    /** Reads [TextLines] from a [Path]. */
    fun Path.readTextLines(scope: CoroutineScope): TextLines
}

internal const val averageLineLength = 200
