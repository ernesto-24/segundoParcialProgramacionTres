package com.example.segundoparcialprogramaciontres.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.segundoparcialprogramaciontres.data.repository.ProductoRepository
import com.example.segundoparcialprogramaciontres.data.repository.TasaCambioRepository
import com.example.segundoparcialprogramaciontres.domain.ConversorMoneda
import com.example.segundoparcialprogramaciontres.domain.model.DetalleProducto
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DetalleProductoViewModel(
    private val productoRepo: ProductoRepository,
    private val tasaRepo: TasaCambioRepository,
    private val conversor: ConversorMoneda
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DetalleProducto>>(UiState.Loading)
    val uiState: StateFlow<UiState<DetalleProducto>> = _uiState.asStateFlow()

    private val _errorPublicaciones = MutableStateFlow(false)
    val errorPublicaciones: StateFlow<Boolean> = _errorPublicaciones.asStateFlow()

    private val _tasas = MutableStateFlow<List<TasaCambio>>(emptyList())

    private var trabajoCarga: Job? = null
    private var trabajoFavorito: Job? = null

    fun cargarDetalle(id: Int) {
        trabajoCarga?.cancel()
        trabajoFavorito?.cancel()
        trabajoCarga = viewModelScope.launch {
            _uiState.value = UiState.Loading
            tasaRepo.obtenerTasas().onSuccess { _tasas.value = it }
            productoRepo.obtenerProducto(id).fold(
                onSuccess = { producto ->
                    val publicaciones = productoRepo.obtenerPublicaciones(producto.id)
                    _errorPublicaciones.value = publicaciones.isFailure
                    val esFavorito = productoRepo.esFavorito(producto.id).first()
                    _uiState.value = UiState.Success(
                        DetalleProducto(
                            producto = producto,
                            publicaciones = publicaciones.getOrDefault(emptyList()),
                            esFavorito = esFavorito
                        )
                    )
                    observarFavorito(producto.id)
                },
                onFailure = {
                    _uiState.value = UiState.Error(MENSAJE_ERROR)
                }
            )
        }
    }

    fun alternarFavorito() {
        val detalle = (_uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (detalle.esFavorito) {
                productoRepo.quitarFavorito(detalle.producto.id)
            } else {
                productoRepo.agregarFavorito(detalle.producto)
            }
        }
    }

    fun precioEn(moneda: Moneda): Double? {
        val detalle = (_uiState.value as? UiState.Success)?.data ?: return null
        return convertir(detalle.producto.precioFinalUsd(), moneda)
    }

    fun precioOriginalEn(moneda: Moneda): Double? {
        val detalle = (_uiState.value as? UiState.Success)?.data ?: return null
        return convertir(detalle.producto.precioUsd, moneda)
    }

    private fun convertir(montoUsd: Double, moneda: Moneda): Double? {
        if (moneda != Moneda.USD && _tasas.value.none { it.moneda == moneda }) return null
        return conversor.convertir(montoUsd, moneda, _tasas.value)
    }

    private fun observarFavorito(id: Int) {
        trabajoFavorito = viewModelScope.launch {
            productoRepo.esFavorito(id).collect { esFavorito ->
                val actual = _uiState.value
                if (actual is UiState.Success && actual.data.esFavorito != esFavorito) {
                    _uiState.value = UiState.Success(actual.data.copy(esFavorito = esFavorito))
                }
            }
        }
    }

    private companion object {
        const val MENSAJE_ERROR = "No se pudo cargar el producto. Revisa tu conexión a internet."
    }
}
