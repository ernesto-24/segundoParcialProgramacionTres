package com.example.segundoparcialprogramaciontres.data.local.datasource

import com.example.segundoparcialprogramaciontres.data.local.dao.PublicacionDao
import com.example.segundoparcialprogramaciontres.data.local.entity.PublicacionEntity

class PublicacionLocalDataSource(private val dao: PublicacionDao) {

    suspend fun guardar(lista: List<PublicacionEntity>) = dao.insertarTodas(lista)

    suspend fun obtenerPorUsuario(userId: Int): List<PublicacionEntity> = dao.obtenerPorUsuario(userId)
}
