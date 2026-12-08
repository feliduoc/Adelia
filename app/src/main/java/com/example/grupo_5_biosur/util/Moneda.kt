package com.example.grupo_5_biosur.util

import java.text.NumberFormat
import java.util.Locale

private val localeChile: Locale =
    Locale.Builder().setLanguage("es").setRegion("CL").build()

/** Formatea un monto en pesos chilenos, por ejemplo "$1.280.491". */
fun formatoCLP(valor: Long): String =
    NumberFormat.getCurrencyInstance(localeChile).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }.format(valor)

/** Formatea cantidades y horas con hasta dos decimales. */
fun formatoNumero(valor: Double): String =
    NumberFormat.getNumberInstance(localeChile).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }.format(valor)

/** Convierte un texto escrito por el usuario en un monto entero, ignorando los puntos de miles. */
fun textoALong(texto: String): Long? {
    val limpio = texto.trim().replace(".", "").replace(" ", "")
    return limpio.toLongOrNull()
}

/** Convierte un texto decimal aceptando coma o punto como separador. */
fun textoADouble(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()

/** Muestra una cantidad sin decimales innecesarios. */
fun doubleATexto(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString()
