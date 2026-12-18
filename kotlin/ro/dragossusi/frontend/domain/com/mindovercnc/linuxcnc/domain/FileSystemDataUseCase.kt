package com.mindovercnc.linuxcnc.domain

import clipboard.Clipboard
import ro.dragossusi.data.linuxcnc.api.FileSystemRepository
import components.filesystem.FileSystemData
import components.filesystem.FileSystemItemData
import ro.dragossusi.ktcnc.rpc.FileResponse
import kotlin.time.ExperimentalTime

class FileSystemDataUseCase(
    private val fileSystemRepository: FileSystemRepository
) {

    @OptIn(ExperimentalTime::class)
    suspend fun FileResponse.toFileSystemData(onItemClick: (FileResponse) -> Unit): FileSystemData {
        val items = fileSystemRepository.getFilesInPath(path)
            .map { item ->
                FileSystemItemData(
                    title = item.name,
                    isDirectory = item.isDirectory,
                    // todo add it back when supported by kotlinx io
                    lastModified = null,
                    path = item.path,
                    onClick = { onItemClick(item) },
                    onCopy = { Clipboard.write(item.path) }
                )
            }
            .sortedWith(compareBy({ !it.isDirectory }, { it.title.lowercase() }))
        return FileSystemData(items)
    }

}
