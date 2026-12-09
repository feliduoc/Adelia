package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.data.remote.ClimaService
import com.example.grupo_5_biosur.data.remote.dto.ClimaActualDto
import com.example.grupo_5_biosur.data.remote.dto.ClimaRespuestaDto
import com.example.grupo_5_biosur.data.repository.ClimaRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClimaRepositoryTest {

    private fun servicioQueResponde(
        respuesta: ClimaRespuestaDto
    ): ClimaService = object : ClimaService {
        override suspend fun obtenerClima(
            latitud: Double,
            longitud: Double,
            variables: String,
            zonaHoraria: String
        ): ClimaRespuestaDto = respuesta
    }

    private fun servicioQueFalla(mensaje: String): ClimaService = object : ClimaService {
        override suspend fun obtenerClima(
            latitud: Double,
            longitud: Double,
            variables: String,
            zonaHoraria: String
        ): ClimaRespuestaDto = error(mensaje)
    }

    @Test
    fun `mapea la respuesta del servicio al modelo de dominio`() = runBlocking {
        val repositorio = ClimaRepositoryImpl(
            servicio = servicioQueResponde(
                ClimaRespuestaDto(
                    actual = ClimaActualDto(
                        temperatura = 18.5,
                        humedad = 62,
                        codigoClima = 61,
                        viento = 12.3,
                        hora = "2026-12-09T10:00"
                    )
                )
            )
        )

        val resultado = repositorio.obtenerClima(-33.4489, -70.6693)

        assertTrue(resultado.isSuccess)
        val clima = resultado.getOrThrow()
        assertEquals(18.5, clima.temperatura, 0.001)
        assertEquals(62, clima.humedad)
        assertEquals(61, clima.codigo)
        assertEquals(12.3, clima.viento, 0.001)
        assertEquals("2026-12-09T10:00", clima.hora)
    }

    @Test
    fun `usa valores por defecto cuando la API omite campos`() = runBlocking {
        val repositorio = ClimaRepositoryImpl(
            servicio = servicioQueResponde(ClimaRespuestaDto(actual = ClimaActualDto()))
        )

        val resultado = repositorio.obtenerClima(0.0, 0.0)

        assertTrue(resultado.isSuccess)
        val clima = resultado.getOrThrow()
        assertEquals(0.0, clima.temperatura, 0.001)
        assertEquals(0, clima.humedad)
        assertEquals(0, clima.codigo)
        assertEquals(0.0, clima.viento, 0.001)
    }

    @Test
    fun `devuelve failure cuando la API no trae datos actuales`() = runBlocking {
        val repositorio = ClimaRepositoryImpl(
            servicio = servicioQueResponde(ClimaRespuestaDto(actual = null))
        )

        val resultado = repositorio.obtenerClima(-33.0, -70.0)

        assertTrue(resultado.isFailure)
    }

    @Test
    fun `devuelve failure cuando el servicio lanza un error`() = runBlocking {
        val repositorio = ClimaRepositoryImpl(
            servicio = servicioQueFalla("Sin conexión")
        )

        val resultado = repositorio.obtenerClima(-33.0, -70.0)

        assertTrue(resultado.isFailure)
        assertEquals("Sin conexión", resultado.exceptionOrNull()?.message)
    }
}
