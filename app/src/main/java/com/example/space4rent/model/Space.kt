package com.example.space4rent.model

import kotlinx.serialization.Serializable

@Serializable
enum class SpaceType {
    PARKING,
    WAREHOUSE,
    OFFICE,
    OTHER
}

@Serializable
data class Space(
    val id: String,
    val ownerId: String,
    val title: String,
    val description: String,
    val address: String,
    val pricePerHour: Double,
    val type: SpaceType,
    val imageUrl: String? = null
)
