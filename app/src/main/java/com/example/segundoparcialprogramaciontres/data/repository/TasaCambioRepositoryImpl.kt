package com.example.segundoparcialprogramaciontres.data.repository

import com.example.segundoparcialprogramaciontres.data.local.datasource.TasaCambioLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.entity.TasaCambioEntity
import com.example.segundoparcialprogramaciontres.data.remote.datasource.TasaCambioRemoteDataSource
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate

class TasaCambioRepositoryImpl(
    private val remoto: TasaCambioRemoteDataSource,
    private val local: TasaCambioLocalDataSource
) : TasaCambioRepository {

    override suspend fun obtenerTasas(): Result<List<TasaCambio>> {
        val hoy = LocalDate.now().toString()
        val deHoy = local.obtenerPorFecha(hoy)
        if (deHoy.isNotEmpty()) return Result.success(aDominio(deHoy))
        return try {
            val entidades = remoto.obtenerTasas()
                .filter { dto -> Moneda.entries.any { it.name == dto.quote } }
                .map { it.toEntity(hoy) }
            if (entidades.isEmpty()) return respaldo(IOException("Respuesta sin tasas"))
            local.guardar(entidades)
            Result.success(aDominio(entidades))
        } catch (e: IOException) {
            respaldo(e)
        } catch (e: HttpException) {
            respaldo(e)
        }
    }

    private suspend fun respaldo(error: Exception): Result<List<TasaCambio>> {
        val guardadas = local.obtenerTodas()
        return if (guardadas.isEmpty()) Result.failure(error) else Result.success(aDominio(guardadas))
    }

    private fun aDominio(entidades: List<TasaCambioEntity>): List<TasaCambio> =
        entidades
            .filter { entidad -> Moneda.entries.any { it.name == entidad.moneda } }
            .map { it.toDomain() }
}
