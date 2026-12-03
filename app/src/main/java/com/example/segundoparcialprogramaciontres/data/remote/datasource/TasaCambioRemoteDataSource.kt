package com.example.segundoparcialprogramaciontres.data.remote.datasource

import com.example.segundoparcialprogramaciontres.data.remote.api.FrankfurterApi
import com.example.segundoparcialprogramaciontres.data.remote.dto.RateDto

class TasaCambioRemoteDataSource(private val api: FrankfurterApi) {

    suspend fun obtenerTasas(): List<RateDto> = api.getRates("USD", "EUR,BOB")
}
