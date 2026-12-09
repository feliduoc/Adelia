package com.example.grupo_5_biosur.ui.state

import com.example.grupo_5_biosur.data.model.Clima

/** Estado de la tarjeta de clima. */
data class ClimaUiState(
    val cargando: Boolean = false,
    val clima: Clima? = null,
    val error: String? = null
)
