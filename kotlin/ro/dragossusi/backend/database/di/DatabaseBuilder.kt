package ro.dragossusi.backend.database.di

import androidx.room.Room
import kotlinx.io.files.Path
import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.backend.database.KtcncDatabase
import java.io.File

fun DI.Builder.bindDatabaseBuilder() {
    bindSingleton {
        val appDir: Path = instance("app_dir")
        val dbFile = File(Path(appDir, DB_NAME).toString())
        Room.databaseBuilder<KtcncDatabase>(
            name = dbFile.absolutePath,
        )
    }
}
