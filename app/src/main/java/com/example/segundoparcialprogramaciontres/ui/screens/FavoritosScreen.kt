package com.example.segundoparcialprogramaciontres.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.segundoparcialprogramaciontres.ExploradorApp
import com.example.segundoparcialprogramaciontres.R
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.ui.components.MensajeVacio
import com.example.segundoparcialprogramaciontres.ui.components.PantallaCargando
import com.example.segundoparcialprogramaciontres.ui.components.PantallaError
import com.example.segundoparcialprogramaciontres.ui.components.ProductoCard
import com.example.segundoparcialprogramaciontres.ui.components.SelectorMoneda
import com.example.segundoparcialprogramaciontres.ui.components.formatearDiferencia
import com.example.segundoparcialprogramaciontres.ui.components.formatearPrecio
import com.example.segundoparcialprogramaciontres.ui.viewmodel.AppViewModelFactory
import com.example.segundoparcialprogramaciontres.ui.viewmodel.FavoritosViewModel
import com.example.segundoparcialprogramaciontres.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreen(
    monedaInicial: Moneda,
    onProductoClick: (Int) -> Unit,
    onVolver: () -> Unit
) {
    val contenedor = (LocalContext.current.applicationContext as ExploradorApp).contenedor
    val viewModel: FavoritosViewModel = viewModel(factory = AppViewModelFactory(contenedor))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val moneda by viewModel.moneda.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()
    val tasasDisponibles by viewModel.tasasDisponibles.collectAsStateWithLifecycle()
    val preciosGuardados by viewModel.preciosGuardados.collectAsStateWithLifecycle()

    var monedaAplicada by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!monedaAplicada) {
            viewModel.cambiarMoneda(monedaInicial)
            monedaAplicada = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(painter = painterResource(R.drawable.ic_volver), contentDescription = "Volver")
                    }
                },
                actions = {
                    SelectorMoneda(
                        monedaSeleccionada = moneda,
                        onSeleccionar = viewModel::cambiarMoneda,
                        conversionDisponible = tasasDisponibles,
                        modifier = Modifier
                            .width(210.dp)
                            .padding(end = 8.dp)
                    )
                }
            )
        },
        bottomBar = {
            val estado = uiState
            if (estado is UiState.Success && estado.data.isNotEmpty()) {
                Surface(tonalElevation = 3.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Total:", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatearPrecio(total, moneda),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    ) { padding ->
        val modificador = Modifier
            .fillMaxSize()
            .padding(padding)
        when (val estado = uiState) {
            is UiState.Loading -> PantallaCargando(modificador)
            is UiState.Error -> PantallaError(
                mensaje = estado.mensaje,
                onReintentar = onVolver,
                modifier = modificador
            )
            is UiState.Success -> {
                if (estado.data.isEmpty()) {
                    MensajeVacio("Aún no tienes favoritos", modificador)
                } else {
                    LazyColumn(
                        modifier = modificador,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(estado.data, key = { it.id }) { producto ->
                            val diferencia = if (producto.id in preciosGuardados) viewModel.diferenciaEn(producto) else null
                            ProductoCard(
                                producto = producto,
                                precio = formatearPrecio(viewModel.precioEn(producto), moneda),
                                esFavorito = true,
                                onClick = { onProductoClick(producto.id) },
                                onFavoritoClick = { viewModel.quitarFavorito(producto.id) },
                                modoQuitar = true,
                                nota = diferencia?.let {
                                    "Cambió " + formatearDiferencia(it, moneda) + " desde que lo guardaste"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
