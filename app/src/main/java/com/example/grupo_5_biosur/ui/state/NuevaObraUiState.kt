package com.example.grupo_5_biosur.ui.state

import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.util.claveDeHoy

/** Campos y errores del formulario de creación de una obra. */
data class NuevaObraUiState(
    val nombre: String = "",
    val fecha: String = claveDeHoy(),
    val horaInicio: String = "",
    val horaFin: String = "",
    val ubicacion: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val personal: List<PersonalObra> = emptyList(),
    val equipamiento: List<EquipamientoObra> = emptyList(),
    val materiales: List<MaterialObra> = emptyList(),
    val nombreError: String? = null,
    val fechaError: String? = null,
    val horarioError: String? = null
)
