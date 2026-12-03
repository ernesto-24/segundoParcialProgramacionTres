package com.example.segundoparcialprogramaciontres.data.repository

import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio

interface TasaCambioRepository {
    suspend fun obtenerTasas(): Result<List<TasaCambio>>
}
