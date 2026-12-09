package com.example.grupo_5_biosur.data.model

/** Clima actual en las coordenadas de una obra. */
data class Clima(
    val temperatura: Double,
    val humedad: Int,
    val viento: Double,
    val codigo: Int,
    val hora: String? = null
)
