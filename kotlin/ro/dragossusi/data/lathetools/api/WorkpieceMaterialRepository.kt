package ro.dragossusi.data.lathetools.api

import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial


/** Repository for [WorkpieceMaterial]. */
interface WorkpieceMaterialRepository {

    /** Insert a [WorkpieceMaterial] into the database. */
    suspend fun insert(wpMaterial: WorkpieceMaterial)

    /** Finds all the [WorkpieceMaterial] in the database. */
    suspend fun findAll(): List<WorkpieceMaterial>
}