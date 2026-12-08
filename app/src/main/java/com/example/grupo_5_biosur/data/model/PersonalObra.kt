package com.example.grupo_5_biosur.data.model

/** Categoría o nivel del personal interno de la empresa. */
enum class CategoriaPersonal(val etiqueta: String) {
    ADMINISTRACION("Administración"),
    SUPERVISION("Supervisión"),
    CAPATAZ("Capataz"),
    MAESTRO("Maestro"),
    AYUDANTE("Ayudante")
}

/**
 * Dotación de personal de una obra.
 * Se guarda como cantidad por equipo y categoría: por ejemplo, Albañilería + Maestro + 1.
 */
data class PersonalObra(
    val id: Long,
    val equipo: String?,                 // null = personal transversal (administración, supervisión)
    val categoria: CategoriaPersonal,
    val cantidad: Int
)
