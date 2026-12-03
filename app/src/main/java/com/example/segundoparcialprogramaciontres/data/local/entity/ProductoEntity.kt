package com.example.segundoparcialprogramaciontres.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "productos",
    foreignKeys = [ForeignKey(
        entity = CategoriaEntity::class,
        parentColumns = ["slug"],
        childColumns = ["categoria_slug"],
        onDelete = ForeignKey.RESTRICT,
        onUpdate = ForeignKey.CASCADE
    )],
    indices = [Index("categoria_slug")]
)
data class ProductoEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    @ColumnInfo(name = "titulo") val titulo: String,
    @ColumnInfo(name = "descripcion") val descripcion: String,
    @ColumnInfo(name = "categoria_slug") val categoriaSlug: String,
    @ColumnInfo(name = "precio_usd") val precioUsd: Double,
    @ColumnInfo(name = "descuento") val descuento: Double,
    @ColumnInfo(name = "rating") val rating: Double,
    @ColumnInfo(name = "stock") val stock: Int,
    @ColumnInfo(name = "imagen_url") val imagenUrl: String,
    @ColumnInfo(name = "actualizado_en") val actualizadoEn: Long
)
