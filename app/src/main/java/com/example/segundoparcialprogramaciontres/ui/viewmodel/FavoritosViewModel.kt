package com.example.segundoparcialprogramaciontres.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.segundoparcialprogramaciontres.data.repository.ProductoRepository
import com.example.segundoparcialprogramaciontres.data.repository.TasaCambioRepository
import com.example.segundoparcialprogramaciontres.domain.ConversorMoneda
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.domain.model.Producto
import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

class FavoritosViewModel(
    private val productoRepo: ProductoRepository,
    private val tasaRepo: TasaCambioRepository,
    private val conversor: ConversorMoneda
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Producto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Producto>>> = _uiState.asStateFlow()

    private val _moneda = MutableStateFlow(Moneda.USD)
    val moneda: StateFlow<Moneda> = _moneda.asStateFlow()

    private val _tasas = MutableStateFlow<List<TasaCambio>>(emptyList())

    private val _tasasCargadas = MutableStateFlow(false)

    private val _tasasDisponibles = MutableStateFlow(false)
    val tasasDisponibles: StateFlow<Boolean> = _tasasDisponibles.asStateFlow()

    val preciosGuardados: StateFlow<Map<Int, Double>> =
        productoRepo.obtenerPreciosGuardados()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val total: StateFlow<Double> =
        combine(_uiState, _moneda, _tasas, _tasasDisponibles) { estado, moneda, _, _ ->
            val productos = (estado as? UiState.Success)?.data.orEmpty()
            productos.sumOf { convertir(it.precioFinalUsd(), moneda) }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    init {
        viewModelScope.launch {
            tasaRepo.obtenerTasas().fold(
                onSuccess = { tasas ->
                    _tasas.value = tasas
                    _tasasDisponibles.value = Moneda.entries
                        .filter { it != Moneda.USD }
                        .all { moneda -> tasas.any { it.moneda == moneda } }
                },
                onFailure = { _tasasDisponibles.value = false }
            )
            _tasasCargadas.value = true
            if (!_tasasDisponibles.value) _moneda.value = Moneda.USD
            productoRepo.obtenerFavoritos().collect { _uiState.value = UiState.Success(it) }
        }
    }

    fun cambiarMoneda(moneda: Moneda) {
        if (moneda != Moneda.USD && _tasasCargadas.value && !_tasasDisponibles.value) return
        _moneda.value = moneda
    }

    fun quitarFavorito(id: Int) {
        viewModelScope.launch { productoRepo.quitarFavorito(id) }
    }

    fun precioEn(producto: Producto): Double = convertir(producto.precioFinalUsd(), _moneda.value)

    fun diferenciaEn(producto: Producto): Double? {
        val guardado = preciosGuardados.value[producto.id] ?: return null
        val diferenciaUsd = producto.precioFinalUsd() - guardado
        if (abs(diferenciaUsd) < UMBRAL_DIFERENCIA) return null
        return convertir(diferenciaUsd, _moneda.value)
    }

    private fun convertir(montoUsd: Double, moneda: Moneda): Double {
        if (moneda != Moneda.USD && !_tasasDisponibles.value) return montoUsd
        return conversor.convertir(montoUsd, moneda, _tasas.value)
    }

    private companion object {
        const val UMBRAL_DIFERENCIA = 0.005
    }
}
