package com.example.segundoparcialprogramaciontres.data.repository

import com.example.segundoparcialprogramaciontres.data.local.datasource.FavoritoLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.datasource.ProductoLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.datasource.PublicacionLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.entity.FavoritoEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.ProductoEntity
import com.example.segundoparcialprogramaciontres.data.remote.datasource.ProductoRemoteDataSource
import com.example.segundoparcialprogramaciontres.data.remote.datasource.PublicacionRemoteDataSource
import com.example.segundoparcialprogramaciontres.data.remote.dto.ProductDto
import com.example.segundoparcialprogramaciontres.domain.model.Categoria
import com.example.segundoparcialprogramaciontres.domain.model.Producto
import com.example.segundoparcialprogramaciontres.domain.model.Publicacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

class ProductoRepositoryImpl(
    private val productoRemoto: ProductoRemoteDataSource,
    private val publicacionRemoto: PublicacionRemoteDataSource,
    private val productoLocal: ProductoLocalDataSource,
    private val publicacionLocal: PublicacionLocalDataSource,
    private val favoritoLocal: FavoritoLocalDataSource
) : ProductoRepository {

    override suspend fun obtenerProductos(limit: Int, skip: Int): Result<Pagina> =
        try {
            val respuesta = productoRemoto.obtenerProductos(limit, skip)
            val entidades = guardar(respuesta.products)
            Result.success(Pagina(entidades.map { it.toDomain() }, respuesta.total))
        } catch (e: IOException) {
            paginaDesdeCache(limit, skip, e)
        } catch (e: HttpException) {
            paginaDesdeCache(limit, skip, e)
        }

    override suspend fun obtenerProducto(id: Int): Result<Producto> =
        try {
            val entidad = guardar(listOf(productoRemoto.obtenerProducto(id))).first()
            Result.success(entidad.toDomain())
        } catch (e: IOException) {
            productoDesdeCache(id, e)
        } catch (e: HttpException) {
            productoDesdeCache(id, e)
        }

    override suspend fun buscar(texto: String): Result<List<Producto>> =
        try {
            val entidades = guardar(productoRemoto.buscar(texto).products)
            Result.success(entidades.map { it.toDomain() })
        } catch (e: IOException) {
            listaDesdeCache(productoLocal.buscar(texto), e)
        } catch (e: HttpException) {
            listaDesdeCache(productoLocal.buscar(texto), e)
        }

    override suspend fun obtenerCategorias(): Result<List<Categoria>> =
        try {
            val entidades = productoRemoto.obtenerCategorias().map { it.toEntity() }
            productoLocal.guardarCategorias(entidades)
            Result.success(entidades.map { it.toDomain() })
        } catch (e: IOException) {
            categoriasDesdeCache(e)
        } catch (e: HttpException) {
            categoriasDesdeCache(e)
        }

    override suspend fun obtenerPorCategoria(slug: String): Result<List<Producto>> =
        try {
            val entidades = guardar(productoRemoto.obtenerPorCategoria(slug).products)
            Result.success(entidades.map { it.toDomain() })
        } catch (e: IOException) {
            listaDesdeCache(productoLocal.obtenerPorCategoria(slug), e)
        } catch (e: HttpException) {
            listaDesdeCache(productoLocal.obtenerPorCategoria(slug), e)
        }

    override suspend fun obtenerPublicaciones(productoId: Int): Result<List<Publicacion>> {
        val userId = (productoId % 10) + 1
        return try {
            val entidades = publicacionRemoto.obtenerPorUsuario(userId).map { it.toEntity() }
            publicacionLocal.guardar(entidades)
            Result.success(entidades.map { it.toDomain() })
        } catch (e: IOException) {
            publicacionesDesdeCache(userId, e)
        } catch (e: HttpException) {
            publicacionesDesdeCache(userId, e)
        }
    }

    override fun obtenerFavoritos(): Flow<List<Producto>> =
        favoritoLocal.obtenerTodos().map { favoritos ->
            favoritos.mapNotNull { productoLocal.obtenerPorId(it.productoId)?.toDomain() }
        }

    override fun obtenerPreciosGuardados(): Flow<Map<Int, Double>> =
        favoritoLocal.obtenerTodos().map { favoritos ->
            favoritos.associate { it.productoId to it.precioUsdGuardado }
        }

    override fun esFavorito(id: Int): Flow<Boolean> = favoritoLocal.existe(id)

    override suspend fun agregarFavorito(producto: Producto) {
        productoLocal.guardarProductos(listOf(producto.toEntity()))
        favoritoLocal.agregar(
            FavoritoEntity(
                productoId = producto.id,
                precioUsdGuardado = producto.precioFinalUsd(),
                fechaAgregado = System.currentTimeMillis()
            )
        )
    }

    override suspend fun quitarFavorito(id: Int) {
        favoritoLocal.quitar(id)
    }

    private suspend fun guardar(productos: List<ProductDto>): List<ProductoEntity> {
        val entidades = productos.map { it.toEntity() }
        productoLocal.guardarProductos(entidades)
        return entidades
    }

    private suspend fun paginaDesdeCache(limit: Int, skip: Int, error: Exception): Result<Pagina> {
        val cache = productoLocal.obtenerTodos()
        val pagina = cache.drop(skip).take(limit)
        if (pagina.isEmpty()) return Result.failure(error)
        return Result.success(Pagina(pagina.map { it.toDomain() }, cache.size))
    }

    private suspend fun productoDesdeCache(id: Int, error: Exception): Result<Producto> {
        val entidad = productoLocal.obtenerPorId(id) ?: return Result.failure(error)
        return Result.success(entidad.toDomain())
    }

    private fun listaDesdeCache(cache: List<ProductoEntity>, error: Exception): Result<List<Producto>> =
        if (cache.isEmpty()) Result.failure(error) else Result.success(cache.map { it.toDomain() })

    private suspend fun categoriasDesdeCache(error: Exception): Result<List<Categoria>> {
        val cache = productoLocal.obtenerCategorias()
        return if (cache.isEmpty()) Result.failure(error) else Result.success(cache.map { it.toDomain() })
    }

    private suspend fun publicacionesDesdeCache(userId: Int, error: Exception): Result<List<Publicacion>> {
        val cache = publicacionLocal.obtenerPorUsuario(userId)
        return if (cache.isEmpty()) Result.failure(error) else Result.success(cache.map { it.toDomain() })
    }
}
