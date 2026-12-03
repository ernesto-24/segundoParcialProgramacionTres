package com.example.segundoparcialprogramaciontres.ui.components

import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.segundoparcialprogramaciontres.domain.model.Moneda

@Composable
fun SelectorMoneda(
    monedaSeleccionada: Moneda,
    onSeleccionar: (Moneda) -> Unit,
    conversionDisponible: Boolean,
    modifier: Modifier = Modifier
) {
    val monedas = Moneda.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        monedas.forEachIndexed { indice, moneda ->
            SegmentedButton(
                selected = moneda == monedaSeleccionada,
                onClick = { onSeleccionar(moneda) },
                shape = SegmentedButtonDefaults.itemShape(index = indice, count = monedas.size),
                enabled = moneda == Moneda.USD || conversionDisponible,
                icon = {},
                label = { Text(moneda.name) }
            )
        }
    }
}
