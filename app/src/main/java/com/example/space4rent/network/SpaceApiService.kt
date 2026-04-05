package com.example.space4rent.network

import com.example.space4rent.model.Space
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SpaceApiService {
    @GET("spaces")
    suspend fun getSpaces(): List<Space>

    @POST("spaces")
    suspend fun addSpace(@Body space: Space): Space
}
