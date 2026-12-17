package ro.dragossusi.backend.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import ro.dragossusi.backend.database.entity.FeedsAndSpeedsEntity

@Dao
abstract class FeedsAndSpeedsDao {
    @Query("SELECT * FROM feed_and_speeds")
    abstract suspend fun getAll(): List<FeedsAndSpeedsEntity>

    @Query("SELECT * FROM feed_and_speeds WHERE insert_id = :insertId")
    abstract suspend fun getByInsertId(insertId: Int): List<FeedsAndSpeedsEntity>

    @Query("SELECT COUNT(id) FROM feed_and_speeds")
    abstract suspend fun getCount(): Long

    @Upsert
    abstract suspend fun upsert(entity: FeedsAndSpeedsEntity)

    @Delete
    abstract suspend fun delete(entity: FeedsAndSpeedsEntity)
}
