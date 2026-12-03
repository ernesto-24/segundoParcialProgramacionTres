package com.example.segundoparcialprogramaciontres.data.repository

import com.example.segundoparcialprogramaciontres.data.local.entity.CategoriaEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.ProductoEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.PublicacionEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.TasaCambioEntity
import com.example.segundoparcialprogramaciontres.data.remote.dto.CategoryDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.PostDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.ProductDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.RateDto
import com.example.segundoparcialprogramaciontres.domain.model.Categoria
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.domain.model.Producto
import com.example.segundoparcialprogramaciontres.domain.model.Publicacion
import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio

fun CategoryDto.toEntity(): CategoriaEntity = CategoriaEntity(slug = slug, nombre = name)

fun CategoriaEntity.toDomain(): Categoria = Categoria(slug = slug, nombre = nombre)

fun ProductDto.toEntity(): ProductoEntity = ProductoEntity(
    id = id,
    titulo = title,
    descripcion = description,
    categoriaSlug = category,
    precioUsd = price,
    descuento = discountPercentage,
    rating = rating,
    stock = stock,
    imagenUrl = thumbnail,
    actualizadoEn = System.currentTimeMillis()
)

fun ProductoEntity.toDomain(): Producto = Producto(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    categoria = categoriaSlug,
    precioUsd = precioUsd,
    descuento = descuento,
    rating = rating,
    stock = stock,
    imagenUrl = imagenUrl
)

fun Producto.toEntity(): ProductoEntity = ProductoEntity(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    categoriaSlug = categoria,
    precioUsd = precioUsd,
    descuento = descuento,
    rating = rating,
    stock = stock,
    imagenUrl = imagenUrl,
    actualizadoEn = System.currentTimeMillis()
)

fun RateDto.toEntity(fechaConsulta: String): TasaCambioEntity = TasaCambioEntity(
    moneda = quote,
    base = base,
    tasa = rate,
    fecha = fechaConsulta
)

fun TasaCambioEntity.toDomain(): TasaCambio = TasaCambio(
    moneda = Moneda.valueOf(moneda),
    tasa = tasa,
    fecha = fecha
)

fun PostDto.toEntity(): PublicacionEntity = PublicacionEntity(
    id = id,
    userId = userId,
    titulo = title,
    contenido = body
)

fun PublicacionEntity.toDomain(): Publicacion = Publicacion(
    id = id,
    userId = userId,
    titulo = titulo,
    contenido = contenido
)
