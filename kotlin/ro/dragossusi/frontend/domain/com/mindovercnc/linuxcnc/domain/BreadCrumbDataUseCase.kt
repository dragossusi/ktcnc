package com.mindovercnc.linuxcnc.domain

import components.breadcrumb.BreadCrumbData
import components.breadcrumb.BreadCrumbItemData
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import ro.dragossusi.ktcnc.rpc.FileResponse

@Suppress("UNUSED_PARAMETER")
class BreadCrumbDataUseCase constructor(
    private val fileSystem: FileSystem
) {

    fun FileResponse.toBreadCrumbData(onItemClick: (Path) -> Unit): BreadCrumbData {
        val directories = path.toPath().directories(isDirectory)

        return BreadCrumbData(
            directories.map { dirPath ->
                BreadCrumbItemData(
                    title = dirPath.segments.lastOrNull() ?: "/",
                    onClick = { onItemClick(dirPath) }
                )
            }
        )
    }

    private fun Path.directories(isDirectory: Boolean): List<Path> {
        val list = mutableListOf<Path>()

        if (isDirectory) {
            list += this
        }

        var parent = this.parent
        while (parent != null) {
            list += parent
            parent = parent.parent
        }
        return list.reversed()
    }
}
