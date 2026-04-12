package com.example.space4rent.model

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    OWNER,
    RENTER
}

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val isPremium: Boolean = false,
    val token: String? = null
)
