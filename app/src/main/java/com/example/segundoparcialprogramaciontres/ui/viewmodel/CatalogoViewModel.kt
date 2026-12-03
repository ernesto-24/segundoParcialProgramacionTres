package com.example.segundoparcialprogramaciontres.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.segundoparcialprogramaciontres.data.repository.ProductoRepository
import com.example.segundoparcialprogramaciontres.data.repository.TasaCambioRepository
import com.example.segundoparcialprogramaciontres.domain.ConversorMoneda
import com.example.segundoparcialprogramaciontres.domain.model.Categoria
import com.example.segundoparcialprogramaciontres.domain.model.CriterioOrden
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.domain.model.Producto
import com.example.segundoparcialprogramaciontres.domain.model.TasaCambio
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatalogoViewModel(
    private val productoRepo: ProductoRepository,
    private val tasaRepo: TasaCambioRepository,
    private val conversor: ConversorMoneda
) : ViewModel() {

    private val _productos = MutableStateFlow<UiState<List<Producto>>>(UiState.Loading)

    private val _criterio = MutableStateFlow<CriterioOrden?>(null)
    val criterio: StateFlow<CriterioOrden?> = _criterio.asStateFlow()

    val uiState: StateFlow<UiState<List<Producto>>> =
        combine(_productos, _criterio) { estado, criterio ->
            if (estado is UiState.Success) UiState.Success(ordenarLista(estado.data, criterio)) else estado
        }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)

    private val _moneda = MutableStateFlow(Moneda.USD)
    val moneda: StateFlow<Moneda> = _moneda.asStateFlow()

    private val _categorias = MutableStateFlow<List<Categoria>>(emptyList())
    val categorias: StateFlow<List<Categoria>> = _categorias.asStateFlow()

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda.asStateFlow()

    private val _categoriaSeleccionada = MutableStateFlow("")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    val idsFavoritos: StateFlow<Set<Int>> =
        productoRepo.obtenerFavoritos()
            .map { lista -> lista.map { it.id }.toSet() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _hayMas = MutableStateFlow(false)
    val hayMas: StateFlow<Boolean> = _hayMas.asStateFlow()

    private val _cargandoMas = MutableStateFlow(false)
    val cargandoMas: StateFlow<Boolean> = _cargandoMas.asStateFlow()

    private val _tasas = MutableStateFlow<List<TasaCambio>>(emptyList())

    private val _tasasDisponibles = MutableStateFlow(false)
    val tasasDisponibles: StateFlow<Boolean> = _tasasDisponibles.asStateFlow()

    private val _avisoTasas = MutableStateFlow<String?>(null)
    val avisoTasas: StateFlow<String?> = _avisoTasas.asStateFlow()

    private var skip = 0
    private var trabajo: Job? = null

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        val siguiente = _productos.value is UiState.Success && enModoTodas() && _hayMas.value
        if (siguiente && _cargandoMas.value) return
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            if (siguiente) cargarSiguientePagina() else cargarInicio()
        }
        if (!siguiente) {
            if (!_tasasDisponibles.value) cargarTasas()
            if (_categorias.value.isEmpty()) cargarCategorias()
        }
    }

    fun buscar(texto: String) {
        _textoBusqueda.value = texto
        _categoriaSeleccionada.value = ""
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            delay(RETARDO_BUSQUEDA)
            cargarInicio()
        }
    }

    fun filtrarPorCategoria(slug: String) {
        _categoriaSeleccionada.value = slug
        _textoBusqueda.value = ""
        trabajo?.cancel()
        trabajo = viewModelScope.launch { cargarInicio() }
    }

    fun ordenar(criterio: CriterioOrden) {
        _criterio.value = if (_criterio.value == criterio) null else criterio
    }

    fun cambiarMoneda(moneda: Moneda) {
        if (moneda != Moneda.USD && !_tasasDisponibles.value) return
        _moneda.value = moneda
    }

    fun alternarFavorito(producto: Producto) {
        viewModelScope.launch {
            if (producto.id in idsFavoritos.value) {
                productoRepo.quitarFavorito(producto.id)
            } else {
                productoRepo.agregarFavorito(producto)
            }
        }
    }

    fun precioEn(producto: Producto): Double {
        val moneda = _moneda.value
        if (moneda != Moneda.USD && !_tasasDisponibles.value) return producto.precioFinalUsd()
        return conversor.convertir(producto.precioFinalUsd(), moneda, _tasas.value)
    }

    private suspend fun cargarInicio() {
        _productos.value = UiState.Loading
        _hayMas.value = false
        _cargandoMas.value = false
        skip = 0
        val texto = _textoBusqueda.value.trim()
        val slug = _categoriaSeleccionada.value
        val resultado = when {
            texto.isNotEmpty() -> productoRepo.buscar(texto)
            slug.isNotEmpty() -> productoRepo.obtenerPorCategoria(slug)
            else -> productoRepo.obtenerProductos(TAMANO_PAGINA, 0).map { pagina ->
                skip = pagina.productos.size
                _hayMas.value = pagina.productos.isNotEmpty() && skip < pagina.total
                pagina.productos
            }
        }
        _productos.value = resultado.fold(
            onSuccess = { UiState.Success(it) },
            onFailure = { UiState.Error(MENSAJE_ERROR) }
        )
    }

    private suspend fun cargarSiguientePagina() {
        val actual = (_productos.value as? UiState.Success)?.data ?: return
        _cargandoMas.value = true
        productoRepo.obtenerProductos(TAMANO_PAGINA, skip).onSuccess { pagina ->
            val idsActuales = actual.map { it.id }.toSet()
            val nuevos = pagina.productos.filterNot { it.id in idsActuales }
            skip += pagina.productos.size
            _hayMas.value = pagina.productos.isNotEmpty() && skip < pagina.total
            _productos.value = UiState.Success(actual + nuevos)
        }
        _cargandoMas.value = false
    }

    private fun cargarTasas() {
        viewModelScope.launch {
            tasaRepo.obtenerTasas().fold(
                onSuccess = { tasas ->
                    _tasas.value = tasas
                    val completas = Moneda.entries
                        .filter { it != Moneda.USD }
                        .all { moneda -> tasas.any { it.moneda == moneda } }
                    _tasasDisponibles.value = completas
                    _avisoTasas.value = if (completas) null else AVISO_TASAS
                    if (!completas) _moneda.value = Moneda.USD
                },
                onFailure = {
                    _tasasDisponibles.value = false
                    _avisoTasas.value = AVISO_TASAS
                    _moneda.value = Moneda.USD
                }
            )
        }
    }

    private fun cargarCategorias() {
        viewModelScope.launch {
            productoRepo.obtenerCategorias().onSuccess { _categorias.value = it }
        }
    }

    private fun enModoTodas(): Boolean =
        _textoBusqueda.value.isBlank() && _categoriaSeleccionada.value.isEmpty()

    private fun ordenarLista(lista: List<Producto>, criterio: CriterioOrden?): List<Producto> =
        when (criterio) {
            null -> lista
            CriterioOrden.PRECIO_ASC -> lista.sortedBy { it.precioFinalUsd() }
            CriterioOrden.PRECIO_DESC -> lista.sortedByDescending { it.precioFinalUsd() }
            CriterioOrden.RATING_DESC -> lista.sortedByDescending { it.rating }
        }

    private companion object {
        const val TAMANO_PAGINA = 30
        const val RETARDO_BUSQUEDA = 400L
        const val MENSAJE_ERROR = "No se pudieron cargar los productos. Revisa tu conexión a internet."
        const val AVISO_TASAS = "Tasas no disponibles, se muestran precios en USD"
    }
}
