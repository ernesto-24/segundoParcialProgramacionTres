package com.example.segundoparcialprogramaciontres.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.segundoparcialprogramaciontres.data.local.entity.PublicacionEntity

@Dao
interface PublicacionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(lista: List<PublicacionEntity>)

    @Query("SELECT * FROM publicaciones WHERE user_id = :userId ORDER BY id")
    suspend fun obtenerPorUsuario(userId: Int): List<PublicacionEntity>
}
