package ro.dragossusi.frontend.app

import kotlinx.io.files.Path

object Files {

    private val homeFile = Path(System.getProperty("user.home"))

    /** This hidden folder will contain the app specific files */
    val appDir = Path(homeFile, ".mindovercnclathe")
}
