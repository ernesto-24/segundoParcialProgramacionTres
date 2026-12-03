package com.example.segundoparcialprogramaciontres.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "favoritos",
    foreignKeys = [ForeignKey(
        entity = ProductoEntity::class,
        parentColumns = ["id"],
        childColumns = ["producto_id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class FavoritoEntity(
    @PrimaryKey @ColumnInfo(name = "producto_id") val productoId: Int,
    @ColumnInfo(name = "precio_usd_guardado") val precioUsdGuardado: Double,
    @ColumnInfo(name = "fecha_agregado") val fechaAgregado: Long
)
