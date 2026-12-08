package com.example.grupo_5_biosur.data.repository

import android.content.Context
import android.util.Log
import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.Entry
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.Suceso
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.data.model.tarifasEquipamientoPorDefecto
import com.example.grupo_5_biosur.data.model.tarifasPersonalPorDefecto
import com.example.grupo_5_biosur.util.GeneradorId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private const val NOMBRE_ARCHIVO = "obras.json"
private const val VERSION_DATOS = 3
private const val TAG = "ObrasRepository"

/**
 * Repositorio persistente basado en un archivo JSON dentro del almacenamiento
 * interno de la app. No requiere permisos ni dependencias externas.
 */
class ObrasRepositoryArchivo(contexto: Context) : ObrasRepository {

    private val archivo = File(contexto.filesDir, NOMBRE_ARCHIVO)
    private val _obras = MutableStateFlow<List<Obra>>(emptyList())
    override val obras: StateFlow<List<Obra>> = _obras.asStateFlow()

    private val _configuracion = MutableStateFlow(ConfiguracionCostos())
    override val configuracion: StateFlow<ConfiguracionCostos> = _configuracion.asStateFlow()

    init {
        val cargadas = cargar()
        _obras.value = cargadas.obras
        _configuracion.value = cargadas.configuracion
        GeneradorId.sincronizar(maxId(cargadas.obras))
    }

    override fun crearObra(
        nombre: String,
        fecha: String,
        horaInicio: String,
        horaFin: String,
        ubicacion: String?,
        personal: List<PersonalObra>,
        equipamiento: List<EquipamientoObra>,
        materiales: List<MaterialObra>
    ): Long {
        val nueva = Obra(
            id = GeneradorId.nuevo(),
            nombre = nombre,
            fecha = fecha,
            horaInicio = horaInicio,
            horaFin = horaFin,
            ubicacion = ubicacion,
            personal = personal,
            equipamiento = equipamiento,
            materiales = materiales
        )
        _obras.update { it + nueva }
        guardar()
        return nueva.id
    }

    override fun guardarPersonal(obraId: Long, personal: List<PersonalObra>) {
        actualizar(obraId) { it.copy(personal = personal) }
    }

    override fun guardarEquipamiento(obraId: Long, equipamiento: List<EquipamientoObra>) {
        actualizar(obraId) { it.copy(equipamiento = equipamiento) }
    }

    override fun guardarMateriales(obraId: Long, materiales: List<MaterialObra>) {
        actualizar(obraId) { it.copy(materiales = materiales) }
    }

    override fun guardarConfiguracion(configuracion: ConfiguracionCostos) {
        _configuracion.value = configuracion
        guardar()
    }

    override fun nuevoSuceso(obraId: Long, principal: Entry) {
        actualizar(obraId) {
            it.copy(sucesos = it.sucesos + Suceso(id = principal.id, principal = principal))
        }
    }

    override fun adjuntar(obraId: Long, sucesoId: Long, entrada: Entry) {
        actualizar(obraId) { obra ->
            obra.copy(
                sucesos = obra.sucesos.map {
                    if (it.id == sucesoId) it.copy(adjuntos = it.adjuntos + entrada) else it
                }
            )
        }
    }

    override fun renombrar(obraId: Long, nombre: String) {
        actualizar(obraId) { it.copy(nombre = nombre) }
    }

    private fun actualizar(obraId: Long, cambio: (Obra) -> Obra) {
        _obras.update { obras ->
            obras.map { if (it.id == obraId) cambio(it) else it }
        }
        guardar()
    }

    // ---------------------------------------------------------------------
    // Persistencia
    // ---------------------------------------------------------------------

    private fun guardar() {
        val raiz = JSONObject().apply {
            put("version", VERSION_DATOS)
            put("configuracion", escribirConfiguracion(_configuracion.value))
            put("obras", JSONArray().apply {
                _obras.value.forEach { put(escribirObra(it)) }
            })
        }

        try {
            val temporal = File(archivo.parentFile, "${archivo.name}.tmp")
            temporal.writeText(raiz.toString(), Charsets.UTF_8)
            if (!temporal.renameTo(archivo)) {
                temporal.copyTo(archivo, overwrite = true)
                temporal.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "No se pudieron guardar las obras", e)
        }
    }

    private fun cargar(): DatosCargados {
        if (!archivo.exists()) return DatosCargados(emptyList(), ConfiguracionCostos())

        return try {
            val raiz = JSONObject(archivo.readText(Charsets.UTF_8))
            val array = raiz.optJSONArray("obras") ?: JSONArray()
            val obras = buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { add(leerObra(it)) }
                }
            }
            DatosCargados(
                obras = obras,
                configuracion = leerConfiguracion(raiz.optJSONObject("configuracion"))
            )
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo leer $NOMBRE_ARCHIVO", e)
            DatosCargados(emptyList(), ConfiguracionCostos())
        }
    }

    // ---------------------------------------------------------------------
    // Serialización JSON
    // ---------------------------------------------------------------------

    private fun escribirObra(obra: Obra): JSONObject = JSONObject().apply {
        put("id", obra.id)
        put("nombre", obra.nombre)
        put("fecha", obra.fecha)
        put("horaInicio", obra.horaInicio)
        put("horaFin", obra.horaFin)
        put("ubicacion", obra.ubicacion ?: JSONObject.NULL)
        put("personal", JSONArray().apply {
            obra.personal.forEach { put(escribirPersonal(it)) }
        })
        put("equipamiento", JSONArray().apply {
            obra.equipamiento.forEach { put(escribirEquipamiento(it)) }
        })
        put("materiales", JSONArray().apply {
            obra.materiales.forEach { put(escribirMaterial(it)) }
        })
        put("sucesos", JSONArray().apply {
            obra.sucesos.forEach { put(escribirSuceso(it)) }
        })
    }

    private fun escribirPersonal(personal: PersonalObra): JSONObject = JSONObject().apply {
        put("id", personal.id)
        put("equipo", personal.equipo ?: JSONObject.NULL)
        put("categoria", personal.categoria.name)
        put("cantidad", personal.cantidad)
    }

    private fun escribirEquipamiento(equipamiento: EquipamientoObra): JSONObject = JSONObject().apply {
        put("id", equipamiento.id)
        put("nombre", equipamiento.nombre)
        put("tipo", equipamiento.tipo.name)
        put("cantidad", equipamiento.cantidad)
        put("observacion", equipamiento.observacion ?: JSONObject.NULL)
    }

    private fun escribirMaterial(material: MaterialObra): JSONObject = JSONObject().apply {
        put("id", material.id)
        put("nombre", material.nombre)
        put("unidad", material.unidad.name)
        put("cantidad", material.cantidad)
        put("precioUnitario", material.precioUnitario)
    }

    private fun escribirSuceso(suceso: Suceso): JSONObject = JSONObject().apply {
        put("id", suceso.id)
        put("principal", escribirEntry(suceso.principal))
        put("adjuntos", JSONArray().apply {
            suceso.adjuntos.forEach { put(escribirEntry(it)) }
        })
    }

    private fun escribirEntry(entry: Entry): JSONObject = JSONObject().apply {
        put("id", entry.id)
        put("hora", entry.hora)
        put("texto", entry.texto ?: JSONObject.NULL)
        put("rutaFoto", entry.rutaFoto ?: JSONObject.NULL)
        put("rutaAudio", entry.rutaAudio ?: JSONObject.NULL)
    }

    private fun escribirConfiguracion(configuracion: ConfiguracionCostos): JSONObject =
        JSONObject().apply {
            put("tarifasPersonal", JSONArray().apply {
                CategoriaPersonal.entries.forEach { categoria ->
                    put(JSONObject().apply {
                        put("categoria", categoria.name)
                        put("valor", configuracion.tarifaPersonal(categoria))
                    })
                }
            })
            put("tarifasEquipamiento", JSONArray().apply {
                TipoEquipamiento.entries.forEach { tipo ->
                    put(JSONObject().apply {
                        put("tipo", tipo.name)
                        put("valor", configuracion.tarifaEquipamiento(tipo))
                    })
                }
            })
            put("herramientaMenorPorcentaje", configuracion.herramientaMenorPorcentaje)
            put("gastosGeneralesPorcentaje", configuracion.gastosGeneralesPorcentaje)
            put("utilidadPorcentaje", configuracion.utilidadPorcentaje)
            put("ivaPorcentaje", configuracion.ivaPorcentaje)
            put("mermaMaterialPorcentaje", configuracion.mermaMaterialPorcentaje)
        }

    private fun leerObra(json: JSONObject): Obra {
        val personal = json.optJSONArray("personal")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { leerPersonal(it) }?.let { add(it) }
                }
            }
        } ?: emptyList()

        val equipamiento = json.optJSONArray("equipamiento")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { leerEquipamiento(it) }?.let { add(it) }
                }
            }
        } ?: emptyList()

        val materiales = json.optJSONArray("materiales")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { leerMaterial(it) }?.let { add(it) }
                }
            }
        } ?: emptyList()

        val sucesos = json.optJSONArray("sucesos")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { add(leerSuceso(it)) }
                }
            }
        } ?: emptyList()

        return Obra(
            id = json.optLong("id"),
            nombre = json.optString("nombre"),
            fecha = json.optString("fecha"),
            horaInicio = json.optString("horaInicio"),
            horaFin = json.optString("horaFin"),
            ubicacion = json.textoONull("ubicacion"),
            personal = personal,
            equipamiento = equipamiento,
            materiales = materiales,
            sucesos = sucesos
        )
    }

    private fun leerPersonal(json: JSONObject): PersonalObra? {
        val categoria = runCatching {
            CategoriaPersonal.valueOf(json.optString("categoria"))
        }.getOrNull() ?: return null

        return PersonalObra(
            id = json.optLong("id"),
            equipo = json.textoONull("equipo"),
            categoria = categoria,
            cantidad = json.optInt("cantidad", 1).coerceAtLeast(1)
        )
    }

    private fun leerEquipamiento(json: JSONObject): EquipamientoObra {
        val tipo = runCatching {
            TipoEquipamiento.valueOf(json.optString("tipo"))
        }.getOrDefault(TipoEquipamiento.OTRO)

        return EquipamientoObra(
            id = json.optLong("id"),
            nombre = json.optString("nombre"),
            tipo = tipo,
            cantidad = json.optInt("cantidad", 1).coerceAtLeast(1),
            observacion = json.textoONull("observacion")
        )
    }

    private fun leerMaterial(json: JSONObject): MaterialObra {
        val unidad = runCatching {
            UnidadMaterial.valueOf(json.optString("unidad"))
        }.getOrDefault(UnidadMaterial.UNIDAD)

        return MaterialObra(
            id = json.optLong("id"),
            nombre = json.optString("nombre"),
            unidad = unidad,
            cantidad = json.optDouble("cantidad", 1.0).coerceAtLeast(0.0),
            precioUnitario = json.optLong("precioUnitario", 0L).coerceAtLeast(0L)
        )
    }

    private fun leerSuceso(json: JSONObject): Suceso {
        val principal = json.optJSONObject("principal")?.let(::leerEntry) ?: Entry(0L, "")
        val adjuntos = json.optJSONArray("adjuntos")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { add(leerEntry(it)) }
                }
            }
        } ?: emptyList()

        return Suceso(
            id = json.optLong("id"),
            principal = principal,
            adjuntos = adjuntos
        )
    }

    private fun leerEntry(json: JSONObject): Entry = Entry(
        id = json.optLong("id"),
        hora = json.optString("hora"),
        texto = json.textoONull("texto"),
        rutaFoto = json.textoONull("rutaFoto"),
        rutaAudio = json.textoONull("rutaAudio")
    )

    private fun leerConfiguracion(json: JSONObject?): ConfiguracionCostos {
        if (json == null) return ConfiguracionCostos()

        val tarifasPersonal = tarifasPersonalPorDefecto.toMutableMap()
        json.optJSONArray("tarifasPersonal")?.let { array ->
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val categoria = runCatching {
                    CategoriaPersonal.valueOf(item.optString("categoria"))
                }.getOrNull() ?: continue
                tarifasPersonal[categoria] = item
                    .optLong("valor", tarifasPersonal.getValue(categoria))
                    .coerceAtLeast(0L)
            }
        }

        val tarifasEquipamiento = tarifasEquipamientoPorDefecto.toMutableMap()
        json.optJSONArray("tarifasEquipamiento")?.let { array ->
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val tipo = runCatching {
                    TipoEquipamiento.valueOf(item.optString("tipo"))
                }.getOrNull() ?: continue
                tarifasEquipamiento[tipo] = item
                    .optLong("valor", tarifasEquipamiento.getValue(tipo))
                    .coerceAtLeast(0L)
            }
        }

        return ConfiguracionCostos(
            tarifasPersonal = tarifasPersonal,
            tarifasEquipamiento = tarifasEquipamiento,
            herramientaMenorPorcentaje = json
                .optInt("herramientaMenorPorcentaje", 3)
                .coerceIn(0, 100),
            gastosGeneralesPorcentaje = json
                .optInt("gastosGeneralesPorcentaje", 8)
                .coerceIn(0, 100),
            utilidadPorcentaje = json
                .optInt("utilidadPorcentaje", 10)
                .coerceIn(0, 100),
            ivaPorcentaje = json
                .optInt("ivaPorcentaje", 19)
                .coerceIn(0, 100),
            mermaMaterialPorcentaje = json
                .optInt("mermaMaterialPorcentaje", 5)
                .coerceIn(0, 100)
        )
    }

    private fun maxId(obras: List<Obra>): Long {
        var maximo = 0L

        fun considerar(id: Long) {
            if (id > maximo) maximo = id
        }

        obras.forEach { obra ->
            considerar(obra.id)
            obra.personal.forEach { considerar(it.id) }
            obra.equipamiento.forEach { considerar(it.id) }
            obra.materiales.forEach { considerar(it.id) }
            obra.sucesos.forEach { suceso ->
                considerar(suceso.id)
                considerar(suceso.principal.id)
                suceso.adjuntos.forEach { considerar(it.id) }
            }
        }
        return maximo
    }
}

private data class DatosCargados(
    val obras: List<Obra>,
    val configuracion: ConfiguracionCostos
)

private fun JSONObject.textoONull(clave: String): String? =
    if (!has(clave) || isNull(clave)) null else optString(clave)
