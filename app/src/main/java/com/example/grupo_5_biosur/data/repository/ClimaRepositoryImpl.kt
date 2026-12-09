package com.example.grupo_5_biosur.data.repository

import com.example.grupo_5_biosur.data.model.Clima
import com.example.grupo_5_biosur.data.remote.ClimaService
import com.example.grupo_5_biosur.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Implementación de [ClimaRepository] sobre Retrofit y Open-Meteo. */
class ClimaRepositoryImpl(
    private val servicio: ClimaService = RetrofitClient.climaService
) : ClimaRepository {

    override suspend fun obtenerClima(latitud: Double, longitud: Double): Result<Clima> =
        withContext(Dispatchers.IO) {
            try {
                val respuesta = servicio.obtenerClima(latitud, longitud)
                val actual = respuesta.actual
                    ?: return@withContext Result.failure(
                        IllegalStateException("La API no devolvió datos del clima")
                    )

                Result.success(
                    Clima(
                        temperatura = actual.temperatura ?: 0.0,
                        humedad = actual.humedad ?: 0,
                        viento = actual.viento ?: 0.0,
                        codigo = actual.codigoClima ?: 0,
                        hora = actual.hora
                    )
                )
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                Result.failure(error)
            }
        }
}
