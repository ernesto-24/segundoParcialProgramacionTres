package com.example.segundoparcialprogramaciontres.data.local.datasource

import com.example.segundoparcialprogramaciontres.data.local.dao.FavoritoDao
import com.example.segundoparcialprogramaciontres.data.local.entity.FavoritoEntity
import kotlinx.coroutines.flow.Flow

class FavoritoLocalDataSource(private val dao: FavoritoDao) {

    suspend fun agregar(fav: FavoritoEntity) = dao.insertar(fav)

    suspend fun quitar(productoId: Int) = dao.eliminar(productoId)

    fun obtenerTodos(): Flow<List<FavoritoEntity>> = dao.obtenerTodos()

    fun existe(productoId: Int): Flow<Boolean> = dao.existe(productoId)
}
