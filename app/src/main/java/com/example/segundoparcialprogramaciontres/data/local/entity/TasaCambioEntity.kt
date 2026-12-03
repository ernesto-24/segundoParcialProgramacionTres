package com.example.segundoparcialprogramaciontres.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasas_cambio")
data class TasaCambioEntity(
    @PrimaryKey @ColumnInfo(name = "moneda") val moneda: String,
    @ColumnInfo(name = "base") val base: String,
    @ColumnInfo(name = "tasa") val tasa: Double,
    @ColumnInfo(name = "fecha") val fecha: String
)
