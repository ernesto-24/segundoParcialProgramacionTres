package com.example.segundoparcialprogramaciontres.domain.model

data class Producto(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val precioUsd: Double,
    val descuento: Double,
    val rating: Double,
    val stock: Int,
    val imagenUrl: String
) {
    fun precioFinalUsd(): Double = precioUsd * (1 - descuento / 100)
}
