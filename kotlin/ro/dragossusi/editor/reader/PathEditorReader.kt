package ro.dragossusi.editor.reader

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.buffered
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.io.readString
import ro.dragossusi.editor.textlines.TextLineContent
import ro.dragossusi.editor.textlines.TextLines

class PathEditorReader(private val fileSystem: FileSystem) : EditorReader {
    override fun Path.readTextLines(scope: CoroutineScope): TextLines {
        val lines = fileSystem.source(this).buffered().use { it.readString().lines() }
        val size = MutableStateFlow(lines.size)

        return object : TextLines {
            override val size = size

            override fun get(index: Int): TextLineContent {
                val text = lines.getOrElse(index) { "" }
                return TextLineContent(index + 1, text)
            }
        }
    }
}
