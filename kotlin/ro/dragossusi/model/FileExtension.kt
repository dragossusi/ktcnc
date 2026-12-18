package ro.dragossusi.model

import kotlinx.io.files.Path

val Path.extension: String
    get() = name.substringAfterLast('.', "")
