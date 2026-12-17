package ro.dragossusi.data.lathetools.api.model

import kotlinx.serialization.Serializable

@Serializable
data class FeedsAndSpeedsEntry(
    val id: Int? = null,
    val insertId: Int,
    val materialId: Int,
    val cssMin: Double,
    val cssMax: Double,
    val feedMin: Double,
    val feedMax: Double,
    val docMin: Double,
    val docMax: Double,
)
