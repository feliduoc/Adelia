package com.example.grupo_5_biosur.data.repository

import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.Entry
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.PersonalObra
import kotlinx.coroutines.flow.StateFlow

/** Fuente única de datos de las obras. */
interface ObrasRepository {

    /** Obras observables; cualquier cambio se refleja automáticamente en la UI. */
    val obras: StateFlow<List<Obra>>

    /** Tarifas globales usadas por el informe. */
    val configuracion: StateFlow<ConfiguracionCostos>

    /** Crea una obra y devuelve su id. */
    fun crearObra(
        nombre: String,
        fecha: String,
        horaInicio: String,
        horaFin: String,
        ubicacion: String?,
        latitud: Double?,
        longitud: Double?,
        personal: List<PersonalObra>,
        equipamiento: List<EquipamientoObra>,
        materiales: List<MaterialObra>
    ): Long

    /** Reemplaza la dotación de personal de una obra. */
    fun guardarPersonal(obraId: Long, personal: List<PersonalObra>)

    /** Reemplaza el equipamiento de una obra. */
    fun guardarEquipamiento(obraId: Long, equipamiento: List<EquipamientoObra>)

    /** Reemplaza los materiales de una obra. */
    fun guardarMateriales(obraId: Long, materiales: List<MaterialObra>)

    /** Guarda las tarifas globales del informe. */
    fun guardarConfiguracion(configuracion: ConfiguracionCostos)

    /** Crea un suceso nuevo dentro de una obra. */
    fun nuevoSuceso(obraId: Long, principal: Entry)

    /** Conecta una entrada a un suceso que ya existe. */
    fun adjuntar(obraId: Long, sucesoId: Long, entrada: Entry)

    /** Cambia el nombre de una obra. */
    fun renombrar(obraId: Long, nombre: String)
}
