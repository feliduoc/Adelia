package com.example.grupo_5_biosur.data.model

/** Resultado de una lectura GPS: coordenadas y una descripción legible. */
data class Ubicacion(
    val latitud: Double,
    val longitud: Double,
    val descripcion: String?
)
