package com.example.segundoparcialprogramaciontres.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.segundoparcialprogramaciontres.ExploradorApp
import com.example.segundoparcialprogramaciontres.R
import com.example.segundoparcialprogramaciontres.domain.model.CriterioOrden
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.ui.components.MensajeVacio
import com.example.segundoparcialprogramaciontres.ui.components.PantallaCargando
import com.example.segundoparcialprogramaciontres.ui.components.PantallaError
import com.example.segundoparcialprogramaciontres.ui.components.ProductoCard
import com.example.segundoparcialprogramaciontres.ui.components.SelectorMoneda
import com.example.segundoparcialprogramaciontres.ui.components.formatearPrecio
import com.example.segundoparcialprogramaciontres.ui.viewmodel.AppViewModelFactory
import com.example.segundoparcialprogramaciontres.ui.viewmodel.CatalogoViewModel
import com.example.segundoparcialprogramaciontres.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    onProductoClick: (Int) -> Unit,
    onFavoritosClick: (Moneda) -> Unit
) {
    val contenedor = (LocalContext.current.applicationContext as ExploradorApp).contenedor
    val viewModel: CatalogoViewModel = viewModel(factory = AppViewModelFactory(contenedor))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val moneda by viewModel.moneda.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val categoriaSeleccionada by viewModel.categoriaSeleccionada.collectAsStateWithLifecycle()
    val criterio by viewModel.criterio.collectAsStateWithLifecycle()
    val idsFavoritos by viewModel.idsFavoritos.collectAsStateWithLifecycle()
    val hayMas by viewModel.hayMas.collectAsStateWithLifecycle()
    val cargandoMas by viewModel.cargandoMas.collectAsStateWithLifecycle()
    val tasasDisponibles by viewModel.tasasDisponibles.collectAsStateWithLifecycle()
    val avisoTasas by viewModel.avisoTasas.collectAsStateWithLifecycle()

    var texto by rememberSaveable { mutableStateOf(viewModel.textoBusqueda.value) }
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explorador de productos") },
                actions = {
                    IconButton(onClick = { onFavoritosClick(moneda) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorito),
                            contentDescription = "Ver favoritos",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SelectorMoneda(
                monedaSeleccionada = moneda,
                onSeleccionar = viewModel::cambiarMoneda,
                conversionDisponible = tasasDisponibles,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            avisoTasas?.let { aviso ->
                Text(
                    text = aviso,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            OutlinedTextField(
                value = texto,
                onValueChange = {
                    texto = it
                    viewModel.buscar(it)
                },
                placeholder = { Text("Buscar productos") },
                leadingIcon = {
                    Icon(painter = painterResource(R.drawable.ic_buscar), contentDescription = null)
                },
                trailingIcon = {
                    if (texto.isNotEmpty()) {
                        IconButton(onClick = {
                            texto = ""
                            viewModel.buscar("")
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_limpiar),
                                contentDescription = "Limpiar búsqueda"
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = categoriaSeleccionada.isEmpty() && texto.isBlank(),
                        onClick = {
                            texto = ""
                            viewModel.filtrarPorCategoria("")
                        },
                        label = { Text("Todas") }
                    )
                }
                items(categorias, key = { it.slug }) { categoria ->
                    FilterChip(
                        selected = categoria.slug == categoriaSeleccionada,
                        onClick = {
                            texto = ""
                            viewModel.filtrarPorCategoria(categoria.slug)
                        },
                        label = { Text(categoria.nombre) }
                    )
                }
            }
            MenuOrden(
                criterio = criterio,
                onOrdenar = viewModel::ordenar,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                when (val estado = uiState) {
                    is UiState.Loading -> PantallaCargando()
                    is UiState.Error -> PantallaError(
                        mensaje = estado.mensaje,
                        onReintentar = viewModel::cargarProductos
                    )
                    is UiState.Success -> {
                        if (estado.data.isEmpty()) {
                            MensajeVacio("No se encontraron productos")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(estado.data, key = { it.id }) { producto ->
                                    ProductoCard(
                                        producto = producto,
                                        precio = formatearPrecio(viewModel.precioEn(producto), moneda),
                                        esFavorito = producto.id in idsFavoritos,
                                        onClick = { onProductoClick(producto.id) },
                                        onFavoritoClick = { viewModel.alternarFavorito(producto) }
                                    )
                                }
                                if (hayMas) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (cargandoMas) {
                                                CircularProgressIndicator()
                                            } else {
                                                Button(onClick = viewModel::cargarProductos) {
                                                    Text("Cargar más")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuOrden(
    criterio: CriterioOrden?,
    onOrdenar: (CriterioOrden) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        TextButton(onClick = { expandido = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_ordenar),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ordenar por: " + (criterio?.let { etiquetaOrden(it) } ?: "Sin orden"))
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            CriterioOrden.entries.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(etiquetaOrden(opcion)) },
                    onClick = {
                        onOrdenar(opcion)
                        expandido = false
                    },
                    trailingIcon = if (opcion == criterio) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = "Seleccionado; tócalo otra vez para quitar el orden"
                            )
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

private fun etiquetaOrden(criterio: CriterioOrden): String = when (criterio) {
    CriterioOrden.PRECIO_ASC -> "Precio: menor a mayor"
    CriterioOrden.PRECIO_DESC -> "Precio: mayor a menor"
    CriterioOrden.RATING_DESC -> "Mejor valorados"
}
