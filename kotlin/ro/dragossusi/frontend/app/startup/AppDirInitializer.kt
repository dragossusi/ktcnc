package ro.dragossusi.frontend.app.startup

import mu.KotlinLogging
import kotlinx.io.files.FileSystem
import ro.dragossusi.frontend.app.Files
import ro.dragossusi.initializer.InitializerStep

class AppDirInitializer(
    private val fileSystem: FileSystem
) : InitializerStep {
    override suspend fun initialise() {
        val appDir = Files.appDir
        fileSystem.createDirectories(appDir)
        logger.info { "Created appDir $appDir" }
    }

    companion object {
        private val logger = KotlinLogging.logger("AppDirInitializer")
    }
}
