package com.example.segundoparcialprogramaciontres.data.local.datasource

import com.example.segundoparcialprogramaciontres.data.local.dao.CategoriaDao
import com.example.segundoparcialprogramaciontres.data.local.dao.ProductoDao
import com.example.segundoparcialprogramaciontres.data.local.entity.CategoriaEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.ProductoEntity

class ProductoLocalDataSource(
    private val productoDao: ProductoDao,
    private val categoriaDao: CategoriaDao
) {

    suspend fun guardarCategorias(lista: List<CategoriaEntity>) = categoriaDao.upsertTodas(lista)

    suspend fun obtenerCategorias(): List<CategoriaEntity> = categoriaDao.obtenerTodas()

    suspend fun guardarProductos(lista: List<ProductoEntity>) {
        if (lista.isEmpty()) return
        val existentes = categoriaDao.obtenerTodas().map { it.slug }.toSet()
        val faltantes = lista
            .map { it.categoriaSlug }
            .distinct()
            .filterNot { it in existentes }
            .map { CategoriaEntity(slug = it, nombre = it) }
        if (faltantes.isNotEmpty()) categoriaDao.upsertTodas(faltantes)
        productoDao.upsertTodos(lista)
    }

    suspend fun obtenerTodos(): List<ProductoEntity> = productoDao.obtenerTodos()

    suspend fun buscar(texto: String): List<ProductoEntity> = productoDao.buscar(texto)

    suspend fun obtenerPorCategoria(slug: String): List<ProductoEntity> = productoDao.obtenerPorCategoria(slug)

    suspend fun obtenerPorId(id: Int): ProductoEntity? = productoDao.obtenerPorId(id)
}
