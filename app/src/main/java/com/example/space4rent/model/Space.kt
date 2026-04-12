package com.example.space4rent.model

import kotlinx.serialization.Serializable

@Serializable
enum class SpaceType {
    PARKING, ROOM, HALL, OFFICE, STORAGE, OTHER
}

@Serializable
data class Space(
    val id: String,
    val ownerId: String,
    val title: String,
    val description: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val pricePerHour: Double? = null,
    val pricePerDay: Double? = null,
    val pricePerMonth: Double? = null,
    val type: SpaceType,
    val amenities: List<String> = emptyList(),
    val imageUrl: String? = null,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isAvailable: Boolean = true
)
