package com.example.segundoparcialprogramaciontres.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.segundoparcialprogramaciontres.data.local.entity.TasaCambioEntity

@Dao
interface TasaCambioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(lista: List<TasaCambioEntity>)

    @Query("SELECT * FROM tasas_cambio WHERE fecha = :fecha")
    suspend fun obtenerPorFecha(fecha: String): List<TasaCambioEntity>

    @Query("SELECT * FROM tasas_cambio")
    suspend fun obtenerTodas(): List<TasaCambioEntity>
}
