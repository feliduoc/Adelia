package com.example.grupo_5_biosur.data.model

/** Unidad en la que se compra o mide un material. */
enum class UnidadMaterial(val etiqueta: String) {
    UNIDAD("Unidad"),
    SACO("Saco"),
    KILO("kg"),
    TONELADA("Tonelada"),
    METRO("m"),
    METRO_CUADRADO("m²"),
    METRO_CUBICO("m³"),
    LITRO("L"),
    CAJA("Caja")
}

/** Un material usado en la obra, con su cantidad y precio unitario. */
data class MaterialObra(
    val id: Long,
    val nombre: String,
    val unidad: UnidadMaterial,
    val cantidad: Double,
    val precioUnitario: Long
)
