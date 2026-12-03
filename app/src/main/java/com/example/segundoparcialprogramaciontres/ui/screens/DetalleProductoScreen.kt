package com.example.segundoparcialprogramaciontres.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.segundoparcialprogramaciontres.ExploradorApp
import com.example.segundoparcialprogramaciontres.R
import com.example.segundoparcialprogramaciontres.domain.model.DetalleProducto
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.ui.components.PantallaCargando
import com.example.segundoparcialprogramaciontres.ui.components.PantallaError
import com.example.segundoparcialprogramaciontres.ui.components.formatearPrecio
import com.example.segundoparcialprogramaciontres.ui.viewmodel.AppViewModelFactory
import com.example.segundoparcialprogramaciontres.ui.viewmodel.DetalleProductoViewModel
import com.example.segundoparcialprogramaciontres.ui.viewmodel.UiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleProductoScreen(
    id: Int,
    onVolver: () -> Unit
) {
    val contenedor = (LocalContext.current.applicationContext as ExploradorApp).contenedor
    val viewModel: DetalleProductoViewModel = viewModel(factory = AppViewModelFactory(contenedor))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorPublicaciones by viewModel.errorPublicaciones.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        if (viewModel.uiState.value !is UiState.Success) viewModel.cargarDetalle(id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (uiState as? UiState.Success)?.data?.producto?.titulo ?: "Detalle",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(painter = painterResource(R.drawable.ic_volver), contentDescription = "Volver")
                    }
                },
                actions = {
                    val estado = uiState
                    if (estado is UiState.Success) {
                        IconButton(onClick = viewModel::alternarFavorito) {
                            if (estado.data.esFavorito) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_favorito),
                                    contentDescription = "Quitar de favoritos",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.ic_favorito_borde),
                                    contentDescription = "Agregar a favoritos"
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        val modificador = Modifier
            .fillMaxSize()
            .padding(padding)
        when (val estado = uiState) {
            is UiState.Loading -> PantallaCargando(modificador)
            is UiState.Error -> PantallaError(
                mensaje = estado.mensaje,
                onReintentar = { viewModel.cargarDetalle(id) },
                modifier = modificador
            )
            is UiState.Success -> ContenidoDetalle(
                detalle = estado.data,
                errorPublicaciones = errorPublicaciones,
                precioEn = viewModel::precioEn,
                precioOriginalEn = viewModel::precioOriginalEn,
                modifier = modificador
            )
        }
    }
}

@Composable
private fun ContenidoDetalle(
    detalle: DetalleProducto,
    errorPublicaciones: Boolean,
    precioEn: (Moneda) -> Double?,
    precioOriginalEn: (Moneda) -> Double?,
    modifier: Modifier = Modifier
) {
    val producto = detalle.producto
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AsyncImage(
                model = producto.imagenUrl,
                contentDescription = producto.titulo,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = producto.titulo, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = producto.categoria,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "⭐ " + String.format(Locale.US, "%.1f", producto.rating) + "   ·   Stock: " + producto.stock,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        item {
            TarjetaPrecios(
                tieneDescuento = producto.descuento > 0,
                precioEn = precioEn,
                precioOriginalEn = precioOriginalEn
            )
        }
        item {
            Text(
                text = "Opiniones de la comunidad",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        when {
            errorPublicaciones -> item {
                Text(
                    text = "No se pudieron cargar las opiniones",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            detalle.publicaciones.isEmpty() -> item {
                Text(
                    text = "Aún no hay opiniones para este producto",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> items(detalle.publicaciones, key = { it.id }) { publicacion ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = publicacion.titulo,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = publicacion.contenido, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPrecios(
    tieneDescuento: Boolean,
    precioEn: (Moneda) -> Double?,
    precioOriginalEn: (Moneda) -> Double?
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Precios", style = MaterialTheme.typography.titleMedium)
            Moneda.entries.forEachIndexed { indice, moneda ->
                if (indice > 0) HorizontalDivider()
                val final = precioEn(moneda)
                val original = precioOriginalEn(moneda)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = moneda.name, style = MaterialTheme.typography.titleSmall)
                    Column(horizontalAlignment = Alignment.End) {
                        if (final == null) {
                            Text(
                                text = "No disponible",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = formatearPrecio(final, moneda),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (tieneDescuento && original != null) {
                                Text(
                                    text = formatearPrecio(original, moneda),
                                    style = MaterialTheme.typography.bodySmall,
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Ahorras " + formatearPrecio(original - final, moneda),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
