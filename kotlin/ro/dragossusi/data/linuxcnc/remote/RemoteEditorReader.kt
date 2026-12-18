package ro.dragossusi.data.linuxcnc.remote

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import mu.KotlinLogging
import kotlinx.io.files.Path
import ro.dragossusi.editor.reader.EditorReader
import ro.dragossusi.editor.textlines.TextLineContent
import ro.dragossusi.editor.textlines.TextLines

/** Remote [EditorReader] backed by [FileSystemRepositoryRemote]. */
class RemoteEditorReader(
    private val fileSystemRepository: FileSystemRepositoryRemote,
) : EditorReader {

    override fun Path.readTextLines(scope: CoroutineScope): TextLines {
        val filePath = this.toString()
        val lines = mutableListOf<String>()
        val size = MutableStateFlow(0)

        scope.launch(Dispatchers.IO) {
            try {
                val loaded = fileSystemRepository.readFileLines(filePath)
                lines.clear()
                lines.addAll(loaded)
                size.value = lines.size
            } catch (e: Exception) {
                LOG.error(e) { "Failed to read remote file $filePath" }
            }
        }

        return object : TextLines {
            override val size = size

            override fun get(index: Int): TextLineContent {
                val content = lines.getOrElse(index) { "" }
                return TextLineContent(index + 1, content)
            }
        }
    }

    companion object {
        private val LOG = KotlinLogging.logger("RemoteEditorReader")
    }
}
