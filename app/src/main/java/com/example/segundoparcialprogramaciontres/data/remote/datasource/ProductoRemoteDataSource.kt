package com.example.segundoparcialprogramaciontres.data.remote.datasource

import com.example.segundoparcialprogramaciontres.data.remote.api.DummyJsonApi
import com.example.segundoparcialprogramaciontres.data.remote.dto.CategoryDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.ProductDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.ProductsResponseDto

class ProductoRemoteDataSource(private val api: DummyJsonApi) {

    suspend fun obtenerProductos(limit: Int, skip: Int): ProductsResponseDto = api.getProducts(limit, skip)

    suspend fun obtenerProducto(id: Int): ProductDto = api.getProduct(id)

    suspend fun buscar(texto: String): ProductsResponseDto = api.search(texto)

    suspend fun obtenerCategorias(): List<CategoryDto> = api.getCategories()

    suspend fun obtenerPorCategoria(slug: String): ProductsResponseDto = api.getByCategory(slug)
}
