package com.example.segundoparcialprogramaciontres.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.segundoparcialprogramaciontres.di.AppContainer

class AppViewModelFactory(private val contenedor: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(CatalogoViewModel::class.java) -> CatalogoViewModel(
            contenedor.productoRepository,
            contenedor.tasaCambioRepository,
            contenedor.conversorMoneda
        )
        modelClass.isAssignableFrom(DetalleProductoViewModel::class.java) -> DetalleProductoViewModel(
            contenedor.productoRepository,
            contenedor.tasaCambioRepository,
            contenedor.conversorMoneda
        )
        modelClass.isAssignableFrom(FavoritosViewModel::class.java) -> FavoritosViewModel(
            contenedor.productoRepository,
            contenedor.tasaCambioRepository,
            contenedor.conversorMoneda
        )
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
