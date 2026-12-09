package com.example.grupo_5_biosur.data.model

/** Una jornada de trabajo registrada en la app. */
data class Obra(
    val id: Long,
    val nombre: String,
    val fecha: String,        // "yyyy-MM-dd"
    val horaInicio: String,   // "HH:mm"
    val horaFin: String,      // "HH:mm"
    val ubicacion: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val personal: List<PersonalObra> = emptyList(),
    val equipamiento: List<EquipamientoObra> = emptyList(),
    val materiales: List<MaterialObra> = emptyList(),
    val sucesos: List<Suceso> = emptyList()
) {
    val totalPersonal: Int get() = personal.sumOf { it.cantidad }
    val totalEquipamiento: Int get() = equipamiento.sumOf { it.cantidad }
}
