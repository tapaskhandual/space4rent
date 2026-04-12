package com.example.space4rent.network

import com.example.space4rent.model.*
import retrofit2.http.*

interface SpaceApiService {
    // --- Auth ---
    @POST("auth/register")
    suspend fun register(@Body user: Map<String, String>): User

    @POST("auth/login")
    suspend fun login(@Body credentials: Map<String, String>): User

    @PATCH("users/{userId}/premium")
    suspend fun updatePremiumStatus(@Path("userId") userId: String, @Body status: Map<String, Boolean>): User

    // --- Spaces ---
    @GET("spaces")
    suspend fun getSpaces(): List<Space>

    @POST("spaces")
    suspend fun addSpace(@Body space: Space): Space

    // --- Bookings ---
    @POST("bookings")
    suspend fun createBooking(@Body booking: Booking): Booking

    @GET("bookings/owner/{ownerId}")
    suspend fun getOwnerBookings(@Path("ownerId") ownerId: String): List<Booking>

    @PATCH("bookings/{bookingId}/status")
    suspend fun updateBookingStatus(
        @Path("bookingId") bookingId: String,
        @Body status: Map<String, String>
    ): Booking

    // --- Chat ---
    @GET("messages/{userId}/{otherId}")
    suspend fun getMessages(@Path("userId") userId: String, @Path("otherId") otherId: String): List<Message>

    @POST("messages")
    suspend fun sendMessage(@Body message: Message): Message
}
