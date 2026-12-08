package com.example.grupo_5_biosur.data.model

/** Una fila de personal dentro del informe. */
data class LineaPersonalInforme(
    val equipo: String,
    val categoria: CategoriaPersonal,
    val cantidad: Int,
    val horas: Double,
    val tarifaHora: Long,
    val subtotal: Long
)

/** Una fila de equipamiento dentro del informe. */
data class LineaEquipamientoInforme(
    val nombre: String,
    val tipo: TipoEquipamiento,
    val cantidad: Int,
    val horas: Double,
    val tarifaHora: Long,
    val subtotal: Long
)

/** Una fila de material dentro del informe. El subtotal ya incluye la merma. */
data class LineaMaterialInforme(
    val nombre: String,
    val unidad: UnidadMaterial,
    val cantidad: Double,
    val precioUnitario: Long,
    val subtotal: Long
)

/** Resultado completo del cálculo del valor de una obra. */
data class InformeObra(
    val duracionHoras: Double,
    val personal: List<LineaPersonalInforme>,
    val equipamiento: List<LineaEquipamientoInforme>,
    val materiales: List<LineaMaterialInforme>,
    val subtotalPersonal: Long,
    val herramientaMenor: Long,
    val subtotalEquipamiento: Long,
    val subtotalMateriales: Long,
    val costoDirecto: Long,
    val gastosGenerales: Long,
    val utilidad: Long,
    val subtotalNeto: Long,
    val iva: Long,
    val total: Long
)
