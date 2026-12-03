package com.example.segundoparcialprogramaciontres.di

import android.content.Context
import com.example.segundoparcialprogramaciontres.data.local.AppDatabase
import com.example.segundoparcialprogramaciontres.data.local.datasource.FavoritoLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.datasource.ProductoLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.datasource.PublicacionLocalDataSource
import com.example.segundoparcialprogramaciontres.data.local.datasource.TasaCambioLocalDataSource
import com.example.segundoparcialprogramaciontres.data.remote.RetrofitClient
import com.example.segundoparcialprogramaciontres.data.remote.datasource.ProductoRemoteDataSource
import com.example.segundoparcialprogramaciontres.data.remote.datasource.PublicacionRemoteDataSource
import com.example.segundoparcialprogramaciontres.data.remote.datasource.TasaCambioRemoteDataSource
import com.example.segundoparcialprogramaciontres.data.repository.ProductoRepository
import com.example.segundoparcialprogramaciontres.data.repository.ProductoRepositoryImpl
import com.example.segundoparcialprogramaciontres.data.repository.TasaCambioRepository
import com.example.segundoparcialprogramaciontres.data.repository.TasaCambioRepositoryImpl
import com.example.segundoparcialprogramaciontres.domain.ConversorMoneda

class AppContainer(context: Context) {

    private val db = AppDatabase.getInstance(context)

    private val productoRemoto = ProductoRemoteDataSource(RetrofitClient.dummyJsonApi)
    private val publicacionRemoto = PublicacionRemoteDataSource(RetrofitClient.jsonPlaceholderApi)
    private val tasaRemoto = TasaCambioRemoteDataSource(RetrofitClient.frankfurterApi)

    private val productoLocal = ProductoLocalDataSource(db.productoDao(), db.categoriaDao())
    private val publicacionLocal = PublicacionLocalDataSource(db.publicacionDao())
    private val favoritoLocal = FavoritoLocalDataSource(db.favoritoDao())
    private val tasaLocal = TasaCambioLocalDataSource(db.tasaCambioDao())

    val productoRepository: ProductoRepository =
        ProductoRepositoryImpl(productoRemoto, publicacionRemoto, productoLocal, publicacionLocal, favoritoLocal)

    val tasaCambioRepository: TasaCambioRepository = TasaCambioRepositoryImpl(tasaRemoto, tasaLocal)

    val conversorMoneda = ConversorMoneda()
}
