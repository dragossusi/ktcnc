package ro.dragossusi.data.lathetools.api

import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry

interface FeedsAndSpeedsRepository {
    suspend fun findAll(): List<FeedsAndSpeedsEntry>
    suspend fun findByInsert(insertId: Int): List<FeedsAndSpeedsEntry>
    suspend fun upsert(entry: FeedsAndSpeedsEntry)
    suspend fun delete(entry: FeedsAndSpeedsEntry)
}
