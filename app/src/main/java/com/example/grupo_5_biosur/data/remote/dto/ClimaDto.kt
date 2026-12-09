package com.example.grupo_5_biosur.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Respuesta de Open-Meteo para el clima actual. */
data class ClimaRespuestaDto(
    @SerializedName("current") val actual: ClimaActualDto? = null
)

data class ClimaActualDto(
    @SerializedName("temperature_2m") val temperatura: Double? = null,
    @SerializedName("relative_humidity_2m") val humedad: Int? = null,
    @SerializedName("weather_code") val codigoClima: Int? = null,
    @SerializedName("wind_speed_10m") val viento: Double? = null,
    @SerializedName("time") val hora: String? = null
)
