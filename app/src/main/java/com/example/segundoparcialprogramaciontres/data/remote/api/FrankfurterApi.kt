package com.example.segundoparcialprogramaciontres.data.remote.api

import com.example.segundoparcialprogramaciontres.data.remote.dto.RateDto
import retrofit2.http.GET
import retrofit2.http.Query

interface FrankfurterApi {

    @GET("rates")
    suspend fun getRates(@Query("base") base: String, @Query("quotes") quotes: String): List<RateDto>
}
