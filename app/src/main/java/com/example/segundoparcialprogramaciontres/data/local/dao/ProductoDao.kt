package com.example.segundoparcialprogramaciontres.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.segundoparcialprogramaciontres.data.local.entity.ProductoEntity

@Dao
interface ProductoDao {

    @Upsert
    suspend fun upsertTodos(lista: List<ProductoEntity>)

    @Query("SELECT * FROM productos ORDER BY id")
    suspend fun obtenerTodos(): List<ProductoEntity>

    @Query("SELECT * FROM productos WHERE titulo LIKE '%' || :texto || '%' OR descripcion LIKE '%' || :texto || '%'")
    suspend fun buscar(texto: String): List<ProductoEntity>

    @Query("SELECT * FROM productos WHERE categoria_slug = :slug")
    suspend fun obtenerPorCategoria(slug: String): List<ProductoEntity>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): ProductoEntity?
}
