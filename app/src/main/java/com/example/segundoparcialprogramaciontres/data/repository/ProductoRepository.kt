package com.example.segundoparcialprogramaciontres.data.repository

import com.example.segundoparcialprogramaciontres.domain.model.Categoria
import com.example.segundoparcialprogramaciontres.domain.model.Producto
import com.example.segundoparcialprogramaciontres.domain.model.Publicacion
import kotlinx.coroutines.flow.Flow

interface ProductoRepository {
    suspend fun obtenerProductos(limit: Int, skip: Int): Result<Pagina>
    suspend fun obtenerProducto(id: Int): Result<Producto>
    suspend fun buscar(texto: String): Result<List<Producto>>
    suspend fun obtenerCategorias(): Result<List<Categoria>>
    suspend fun obtenerPorCategoria(slug: String): Result<List<Producto>>

    suspend fun obtenerPublicaciones(productoId: Int): Result<List<Publicacion>>

    fun obtenerFavoritos(): Flow<List<Producto>>
    fun obtenerPreciosGuardados(): Flow<Map<Int, Double>>
    fun esFavorito(id: Int): Flow<Boolean>
    suspend fun agregarFavorito(producto: Producto)
    suspend fun quitarFavorito(id: Int)
}

data class Pagina(val productos: List<Producto>, val total: Int)
