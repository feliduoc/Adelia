package com.example.grupo_5_biosur.data.repository

import com.example.grupo_5_biosur.data.model.Clima

/** Fuente de datos del clima para una ubicación. */
interface ClimaRepository {

    /** Obtiene el clima actual en las coordenadas indicadas. */
    suspend fun obtenerClima(latitud: Double, longitud: Double): Result<Clima>
}
