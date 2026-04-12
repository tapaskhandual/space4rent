package com.example.space4rent.model

import kotlinx.serialization.Serializable

@Serializable
enum class BookingStatus {
    PENDING, ACCEPTED, REJECTED, COMPLETED, CANCELLED
}

@Serializable
data class Booking(
    val id: String,
    val spaceId: String,
    val renterId: String,
    val ownerId: String,
    val startTime: String,
    val endTime: String,
    val totalPrice: Double,
    val status: BookingStatus = BookingStatus.PENDING
)
