package ro.dragossusi.data.lathetools.api.model

import kotlinx.serialization.Serializable

@Serializable
data class WorkpieceMaterial(
    val id: Int? = null,
    val name: String,
)
