package com.example.grupo_5_biosur.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val FORMATO_CLAVE = "yyyy-MM-dd"

/** Fecha de hoy como texto "2026-10-22"; sirve para identificar y ordenar los días. */
fun claveDeHoy(): String =
    SimpleDateFormat(FORMATO_CLAVE, Locale.US).format(Date())

/** Hora actual con el formato que se muestra en cada entrada, por ejemplo "2:05 pm". */
fun horaActual(): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

/** Convierte "2026-10-22" en "Jueves 22 de octubre de 2026". */
fun fechaLarga(clave: String): String {
    val fecha: Date = try {
        SimpleDateFormat(FORMATO_CLAVE, Locale.US).parse(clave)
    } catch (e: Exception) {
        null
    } ?: return clave
    val espanolChile = Locale.Builder().setLanguage("es").setRegion("CL").build()
    return SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", espanolChile)
        .format(fecha)
        .replaceFirstChar { it.uppercase() }
}

/** Convierte "2026-10-22" en "22/10/2026" para los campos del formulario. */
fun fechaCorta(clave: String): String {
    val fecha: Date = try {
        SimpleDateFormat(FORMATO_CLAVE, Locale.US).parse(clave)
    } catch (e: Exception) {
        null
    } ?: return clave
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fecha)
}

/** Convierte una hora "HH:mm" a minutos desde medianoche. Devuelve null si no es válida. */
fun horaAMinutos(hora: String): Int? {
    val partes = hora.split(":")
    if (partes.size != 2) return null
    val horas = partes[0].toIntOrNull() ?: return null
    val minutos = partes[1].toIntOrNull() ?: return null
    if (horas !in 0..23 || minutos !in 0..59) return null
    return horas * 60 + minutos
}

/** Convierte una fecha "yyyy-MM-dd" al milisegundo que espera DatePicker (UTC). */
fun fechaAMillisUTC(clave: String): Long? = try {
    val formato = SimpleDateFormat(FORMATO_CLAVE, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    formato.parse(clave)?.time
} catch (e: Exception) {
    null
}

/** Convierte el milisegundo que entrega DatePicker a una fecha "yyyy-MM-dd". */
fun millisUTCaClave(millis: Long): String {
    val formato = SimpleDateFormat(FORMATO_CLAVE, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formato.format(Date(millis))
}
