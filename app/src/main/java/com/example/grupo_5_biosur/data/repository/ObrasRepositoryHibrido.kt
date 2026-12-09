package com.example.grupo_5_biosur.data.repository

import android.util.Log
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.Entry
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.remote.ObrasService
import com.example.grupo_5_biosur.data.remote.aDto
import com.example.grupo_5_biosur.data.remote.aModelo
import com.example.grupo_5_biosur.data.remote.fusionarObras
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "ObrasSync"

/**
 * Repositorio offline-first: la copia local responde de inmediato y cada cambio
 * se envía al backend en segundo plano. Si no hay red, la app sigue funcionando.
 */
class ObrasRepositoryHibrido(
    private val local: ObrasRepositoryArchivo,
    private val remoto: ObrasService
) : ObrasRepository {

    // Un solo hilo evita que dos envíos del mismo cambio se pisen.
    private val alcance = CoroutineScope(
        SupervisorJob() + Dispatchers.IO.limitedParallelism(1)
    )

    override val obras: StateFlow<List<Obra>> get() = local.obras
    override val configuracion: StateFlow<ConfiguracionCostos> get() = local.configuracion

    /** Descarga las obras del servidor y sube las que solo existen en el teléfono. */
    fun iniciarSincronizacion() {
        alcance.launch {
            val remotas = runCatching { remoto.listar() }.getOrNull() ?: return@launch
            val locales = local.obras.value
            val remotasPorId = remotas.associateBy { it.id }

            // Si una obra existe en ambos lados, gana la copia local para no
            // perder ediciones hechas sin conexión. Las remotas nuevas se agregan.
            local.reemplazarObras(fusionarObras(locales, remotas))

            locales.forEach { obra ->
                val remota = remotasPorId[obra.id]
                if (remota == null || remota.aModelo() != obra) {
                    subir(obra.id)
                }
            }
            sincronizarConfiguracion()
        }
    }

    override fun crearObra(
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
    ): Long {
        val id = local.crearObra(
            nombre, fecha, horaInicio, horaFin, ubicacion, latitud, longitud,
            personal, equipamiento, materiales
        )
        subir(id)
        return id
    }

    override fun guardarPersonal(obraId: Long, personal: List<PersonalObra>) {
        local.guardarPersonal(obraId, personal)
        subir(obraId)
    }

    override fun guardarEquipamiento(obraId: Long, equipamiento: List<EquipamientoObra>) {
        local.guardarEquipamiento(obraId, equipamiento)
        subir(obraId)
    }

    override fun guardarMateriales(obraId: Long, materiales: List<MaterialObra>) {
        local.guardarMateriales(obraId, materiales)
        subir(obraId)
    }

    override fun guardarConfiguracion(configuracion: ConfiguracionCostos) {
        local.guardarConfiguracion(configuracion)
        alcance.launch {
            runCatching { remoto.guardarConfiguracion(configuracion.aDto()) }
                .onFailure { Log.w(TAG, "No se pudo guardar la configuración remota", it) }
        }
    }

    override fun nuevoSuceso(obraId: Long, principal: Entry) {
        local.nuevoSuceso(obraId, principal)
        subir(obraId)
    }

    override fun adjuntar(obraId: Long, sucesoId: Long, entrada: Entry) {
        local.adjuntar(obraId, sucesoId, entrada)
        subir(obraId)
    }

    override fun renombrar(obraId: Long, nombre: String) {
        local.renombrar(obraId, nombre)
        subir(obraId)
    }

    private fun subir(obraId: Long) {
        alcance.launch {
            val obra = local.obras.value.firstOrNull { it.id == obraId } ?: return@launch
            runCatching { remoto.guardar(obra.aDto()) }
                .onFailure { Log.w(TAG, "No se pudo sincronizar la obra $obraId", it) }
        }
    }

    private suspend fun sincronizarConfiguracion() {
        val remota = runCatching { remoto.obtenerConfiguracion() }.getOrNull() ?: return
        val modelo = remota.aModelo()
        val localActual = local.configuracion.value

        if (modelo == ConfiguracionCostos() && localActual != ConfiguracionCostos()) {
            // El servidor recién se estrena: conserva la configuración del teléfono.
            runCatching { remoto.guardarConfiguracion(localActual.aDto()) }
                .onFailure { Log.w(TAG, "No se pudo inicializar la configuración remota", it) }
        } else {
            local.guardarConfiguracion(modelo)
        }
    }
}
