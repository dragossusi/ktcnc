package com.mindovercnc.linuxcnc.domain

import components.breadcrumb.BreadCrumbData
import components.breadcrumb.BreadCrumbItemData
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import ro.dragossusi.ktcnc.rpc.FileResponse
import java.nio.file.Paths

@Suppress("UNUSED_PARAMETER")
class BreadCrumbDataUseCase constructor(
    private val fileSystem: FileSystem
) {

    fun FileResponse.toBreadCrumbData(
        rootPath: Path? = null,
        onItemClick: (Path) -> Unit,
    ): BreadCrumbData {
        val normalizedRoot = rootPath?.normalizedPath()
        val directories = Path(path).normalizedPath().directories(isDirectory, normalizedRoot)

        return BreadCrumbData(
            directories.map { dirPath ->
                BreadCrumbItemData(
                    title = dirPath.name.ifEmpty { "/" },
                    onClick = { onItemClick(dirPath) }
                )
            }
        )
    }

    private fun Path.directories(isDirectory: Boolean, rootPath: Path?): List<Path> {
        val list = mutableListOf<Path>()

        if (isDirectory) {
            list += this
            if (rootPath != null && this == rootPath) {
                return list
            }
        }

        var parent = this.parent
        while (parent != null) {
            list += parent
            if (rootPath != null && parent == rootPath) {
                break
            }
            parent = parent.parent
        }
        return list.reversed()
    }

    private fun Path.normalizedPath(): Path =
        Path(Paths.get(toString()).normalize().toString())
}
