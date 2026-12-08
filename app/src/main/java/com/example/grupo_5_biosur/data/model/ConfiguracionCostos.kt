package com.example.grupo_5_biosur.data.model

/** Tarifas de referencia usadas cuando no hay una configuración guardada. */
val tarifasPersonalPorDefecto: Map<CategoriaPersonal, Long> = mapOf(
    CategoriaPersonal.ADMINISTRACION to 6_500L,
    CategoriaPersonal.SUPERVISION to 10_500L,
    CategoriaPersonal.CAPATAZ to 8_500L,
    CategoriaPersonal.MAESTRO to 7_000L,
    CategoriaPersonal.AYUDANTE to 4_000L
)

/** Tarifas de referencia por hora. La herramienta menor se calcula como porcentaje. */
val tarifasEquipamientoPorDefecto: Map<TipoEquipamiento, Long> = mapOf(
    TipoEquipamiento.MAQUINARIA_PESADA to 22_000L,
    TipoEquipamiento.MAQUINARIA_LIVIANA to 3_000L,
    TipoEquipamiento.HERRAMIENTA to 0L,
    TipoEquipamiento.VEHICULO to 9_000L,
    TipoEquipamiento.EQUIPO_AUXILIAR to 3_000L,
    TipoEquipamiento.OTRO to 5_000L
)

/**
 * Tarifas globales para estimar el valor de una obra.
 * Son editables porque los precios reales cambian por empresa, región y tipo de trabajo.
 */
data class ConfiguracionCostos(
    val tarifasPersonal: Map<CategoriaPersonal, Long> = tarifasPersonalPorDefecto,
    val tarifasEquipamiento: Map<TipoEquipamiento, Long> = tarifasEquipamientoPorDefecto,
    val herramientaMenorPorcentaje: Int = 3,
    val gastosGeneralesPorcentaje: Int = 8,
    val utilidadPorcentaje: Int = 10,
    val ivaPorcentaje: Int = 19,
    val mermaMaterialPorcentaje: Int = 5
) {
    fun tarifaPersonal(categoria: CategoriaPersonal): Long =
        tarifasPersonal[categoria] ?: tarifasPersonalPorDefecto.getValue(categoria)

    fun tarifaEquipamiento(tipo: TipoEquipamiento): Long =
        tarifasEquipamiento[tipo] ?: tarifasEquipamientoPorDefecto.getValue(tipo)
}
