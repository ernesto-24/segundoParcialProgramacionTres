package com.example.segundoparcialprogramaciontres.domain.model

data class DetalleProducto(
    val producto: Producto,
    val publicaciones: List<Publicacion>,
    val esFavorito: Boolean
)
