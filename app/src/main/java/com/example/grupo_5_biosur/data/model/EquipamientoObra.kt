package com.example.grupo_5_biosur.data.model

/** Tipo de equipo o recurso material presente en la obra. */
enum class TipoEquipamiento(val etiqueta: String) {
    MAQUINARIA_PESADA("Maquinaria pesada"),
    MAQUINARIA_LIVIANA("Maquinaria liviana"),
    HERRAMIENTA("Herramienta"),
    VEHICULO("Vehículo"),
    EQUIPO_AUXILIAR("Equipo auxiliar"),
    OTRO("Otro")
}

/** Un equipo, herramienta o vehículo asignado a la obra. */
data class EquipamientoObra(
    val id: Long,
    val nombre: String,
    val tipo: TipoEquipamiento,
    val cantidad: Int,
    val observacion: String? = null
)
