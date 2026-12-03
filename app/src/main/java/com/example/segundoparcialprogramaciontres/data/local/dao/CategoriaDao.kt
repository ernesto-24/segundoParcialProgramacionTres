package com.example.segundoparcialprogramaciontres.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.segundoparcialprogramaciontres.data.local.entity.CategoriaEntity

@Dao
interface CategoriaDao {

    @Upsert
    suspend fun upsertTodas(lista: List<CategoriaEntity>)

    @Query("SELECT * FROM categorias ORDER BY nombre")
    suspend fun obtenerTodas(): List<CategoriaEntity>
}
