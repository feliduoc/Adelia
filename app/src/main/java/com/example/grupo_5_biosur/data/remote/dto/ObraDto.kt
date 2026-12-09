package com.example.grupo_5_biosur.data.remote.dto

import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial

/**
 * Contratos JSON que comparte la app con los microservicios.
 * Los nombres coinciden con las columnas y enums del backend Spring Boot.
 */
data class ObraDto(
    val id: Long,
    val nombre: String,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val ubicacion: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val personal: List<PersonalDto> = emptyList(),
    val equipamiento: List<EquipamientoDto> = emptyList(),
    val materiales: List<MaterialDto> = emptyList(),
    val sucesos: List<SucesoDto> = emptyList()
)

data class PersonalDto(
    val id: Long,
    val equipo: String? = null,
    val categoria: CategoriaPersonal,
    val cantidad: Int
)

data class EquipamientoDto(
    val id: Long,
    val nombre: String,
    val tipo: TipoEquipamiento,
    val cantidad: Int,
    val observacion: String? = null
)

data class MaterialDto(
    val id: Long,
    val nombre: String,
    val unidad: UnidadMaterial,
    val cantidad: Double,
    val precioUnitario: Long
)

data class EntradaDto(
    val id: Long,
    val hora: String,
    val texto: String? = null,
    val rutaFoto: String? = null,
    val rutaAudio: String? = null
)

data class SucesoDto(
    val id: Long,
    val principal: EntradaDto,
    val adjuntos: List<EntradaDto> = emptyList()
)

data class ConfiguracionDto(
    val tarifasPersonal: Map<CategoriaPersonal, Long>,
    val tarifasEquipamiento: Map<TipoEquipamiento, Long>,
    val herramientaMenorPorcentaje: Int,
    val gastosGeneralesPorcentaje: Int,
    val utilidadPorcentaje: Int,
    val ivaPorcentaje: Int,
    val mermaMaterialPorcentaje: Int
)
