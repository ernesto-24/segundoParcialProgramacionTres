package com.example.segundoparcialprogramaciontres.ui.components

import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import java.util.Locale
import kotlin.math.abs

fun formatearPrecio(monto: Double, moneda: Moneda): String =
    String.format(Locale.US, "%s %.2f", moneda.simbolo, monto)

fun formatearDiferencia(monto: Double, moneda: Moneda): String {
    val signo = if (monto > 0) "+" else "-"
    return signo + formatearPrecio(abs(monto), moneda)
}
