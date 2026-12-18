package ro.dragossusi.editor.impl

import kotlinx.io.buffered
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.io.decodeFromSource
import kotlinx.serialization.json.io.encodeToSink
import ro.dragossusi.editor.EditorTheme
import ro.dragossusi.editor.EditorThemeLoader

@OptIn(ExperimentalSerializationApi::class)
class EditorThemeLoaderImpl(private val json: Json, private val fileSystem: FileSystem) : EditorThemeLoader {

    override suspend fun load(file: Path): EditorTheme? {
        if (!fileSystem.exists(file)) return null
        return fileSystem.source(file).buffered().use { source ->
            json.decodeFromSource(EditorTheme.serializer(), source)
        }
    }

    override suspend fun export(file: Path, theme: EditorTheme) {
        fileSystem.sink(file).buffered().use { sink ->
            json.encodeToSink(EditorTheme.serializer(), theme, sink)
        }
    }
}
