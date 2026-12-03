package com.example.segundoparcialprogramaciontres.data.local.datasource

import com.example.segundoparcialprogramaciontres.data.local.dao.TasaCambioDao
import com.example.segundoparcialprogramaciontres.data.local.entity.TasaCambioEntity

class TasaCambioLocalDataSource(private val dao: TasaCambioDao) {

    suspend fun guardar(lista: List<TasaCambioEntity>) = dao.insertarTodas(lista)

    suspend fun obtenerPorFecha(fecha: String): List<TasaCambioEntity> = dao.obtenerPorFecha(fecha)

    suspend fun obtenerTodas(): List<TasaCambioEntity> = dao.obtenerTodas()
}
