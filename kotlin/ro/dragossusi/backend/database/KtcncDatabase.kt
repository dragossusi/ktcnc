package ro.dragossusi.backend.database

import androidx.room.Database
import androidx.room.RoomDatabase
import ro.dragossusi.backend.database.dao.CuttingInsertDao
import ro.dragossusi.backend.database.dao.FeedsAndSpeedsDao
import ro.dragossusi.backend.database.dao.LatheToolDao
import ro.dragossusi.backend.database.dao.ToolHolderDao
import ro.dragossusi.backend.database.dao.WorkPieceMaterialDao
import ro.dragossusi.backend.database.entity.*

@Database(
    entities = [
        CuttingInsertEntity::class,
        FeedsAndSpeedsEntity::class,
        LatheToolEntity::class,
        ToolHolderEntity::class,
        WorkpieceMaterialEntity::class,
    ],
    version = 1,
)
abstract class KtcncDatabase : RoomDatabase() {
    abstract val cuttingInsertDao: CuttingInsertDao
    abstract val feedsAndSpeedsDao: FeedsAndSpeedsDao
    abstract val latheToolDao: LatheToolDao
    abstract val toolHolderDao: ToolHolderDao
    abstract val workPieceMaterialDao: WorkPieceMaterialDao
}
