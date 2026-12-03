package com.example.segundoparcialprogramaciontres.domain

import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio

class ConversorMoneda {

    fun convertir(montoUsd: Double, destino: Moneda, tasas: List<TasaCambio>): Double {
        if (destino == Moneda.USD) return montoUsd
        val tasa = tasas.firstOrNull { it.moneda == destino }
            ?: throw IllegalStateException("No hay tasa de cambio para ${destino.name}")
        return montoUsd * tasa.tasa
    }
}
