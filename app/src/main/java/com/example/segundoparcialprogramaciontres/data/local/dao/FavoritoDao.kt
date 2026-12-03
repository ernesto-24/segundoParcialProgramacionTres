package com.example.segundoparcialprogramaciontres.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.segundoparcialprogramaciontres.data.local.entity.FavoritoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(fav: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE producto_id = :productoId")
    suspend fun eliminar(productoId: Int)

    @Query("SELECT * FROM favoritos ORDER BY fecha_agregado DESC")
    fun obtenerTodos(): Flow<List<FavoritoEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE producto_id = :productoId)")
    fun existe(productoId: Int): Flow<Boolean>
}
