package com.example.grupo_5_biosur.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.grupo_5_biosur.data.local.GrabadorAudio
import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.Entry
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.data.repository.ObrasRepository
import com.example.grupo_5_biosur.data.repository.ObrasRepositoryArchivo
import com.example.grupo_5_biosur.ui.state.AdeliaUiState
import com.example.grupo_5_biosur.ui.state.NuevaObraUiState
import com.example.grupo_5_biosur.ui.state.Pantalla
import com.example.grupo_5_biosur.util.GeneradorId
import com.example.grupo_5_biosur.util.fechaAMillisUTC
import com.example.grupo_5_biosur.util.horaAMinutos
import com.example.grupo_5_biosur.util.horaActual
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel de la app: concentra el estado de la UI y las acciones del usuario.
 * Las pantallas solo observan [estado] y le envían eventos.
 */
class AdeliaViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio: ObrasRepository = ObrasRepositoryArchivo(application)
    private val grabador = GrabadorAudio(application)

    private val _estado = MutableStateFlow(AdeliaUiState())
    val estado: StateFlow<AdeliaUiState> = _estado.asStateFlow()

    private var temporizadorGrabacion: Job? = null

    init {
        viewModelScope.launch {
            repositorio.obras.collect { obras ->
                _estado.update { estado ->
                    val abierta = estado.obraAbiertaId
                    val sigueExistiendo = obras.any { it.id == abierta }
                    estado.copy(
                        obras = obras,
                        obraAbiertaId = if (sigueExistiendo) abierta else null
                    )
                }
            }
        }

        viewModelScope.launch {
            repositorio.configuracion.collect { configuracion ->
                _estado.update { it.copy(configuracionCostos = configuracion) }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Navegación
    // ---------------------------------------------------------------------

    fun abrirObra(id: Long) {
        _estado.update { it.copy(obraAbiertaId = id, pantalla = Pantalla.OBRA) }
    }

    fun verObras() {
        // No se cambia de pantalla mientras hay una grabación en curso
        if (!_estado.value.grabando) {
            _estado.update { it.copy(pantalla = Pantalla.OBRAS) }
        }
    }

    fun abrirGestionObra() {
        val estado = _estado.value
        if (!estado.grabando && estado.obraAbierta != null) {
            _estado.update { it.copy(pantalla = Pantalla.GESTION_OBRA) }
        }
    }

    fun volverAObra() {
        _estado.update {
            it.copy(pantalla = if (it.obraAbierta != null) Pantalla.OBRA else Pantalla.OBRAS)
        }
    }

    fun abrirInforme() {
        val estado = _estado.value
        if (!estado.grabando && estado.obraAbierta != null) {
            _estado.update { it.copy(pantalla = Pantalla.INFORME) }
        }
    }

    /** Abre directamente el informe de una obra desde el listado. */
    fun abrirInformeDeObra(id: Long) {
        if (_estado.value.grabando) return
        _estado.update { it.copy(obraAbiertaId = id, pantalla = Pantalla.INFORME) }
    }

    fun abrirConfiguracionCostos() {
        _estado.update { it.copy(pantalla = Pantalla.CONFIGURACION_COSTOS) }
    }

    fun volverAInforme() {
        _estado.update {
            it.copy(pantalla = if (it.obraAbierta != null) Pantalla.INFORME else Pantalla.OBRAS)
        }
    }

    // ---------------------------------------------------------------------
    // Creación de obras
    // ---------------------------------------------------------------------

    fun abrirFormularioNuevaObra() {
        if (_estado.value.grabando) return
        _estado.update {
            it.copy(
                pantalla = Pantalla.NUEVA_OBRA,
                nuevaObra = NuevaObraUiState()
            )
        }
    }

    fun cancelarNuevaObra() {
        _estado.update {
            it.copy(pantalla = if (it.obraAbierta != null) Pantalla.OBRA else Pantalla.OBRAS)
        }
    }

    fun actualizarNombreNuevaObra(nombre: String) {
        _estado.update {
            it.copy(nuevaObra = it.nuevaObra.copy(nombre = nombre, nombreError = null))
        }
    }

    fun actualizarFechaNuevaObra(fecha: String) {
        _estado.update {
            it.copy(nuevaObra = it.nuevaObra.copy(fecha = fecha, fechaError = null))
        }
    }

    fun actualizarHoraInicioNuevaObra(hora: String) {
        _estado.update {
            it.copy(nuevaObra = it.nuevaObra.copy(horaInicio = hora, horarioError = null))
        }
    }

    fun actualizarHoraFinNuevaObra(hora: String) {
        _estado.update {
            it.copy(nuevaObra = it.nuevaObra.copy(horaFin = hora, horarioError = null))
        }
    }

    fun guardarPersonalNuevaObra(
        id: Long?,
        equipo: String?,
        categoria: CategoriaPersonal,
        cantidad: Int
    ) {
        val cantidadSegura = cantidad.coerceIn(1, 99)
        _estado.update { estado ->
            val actual = estado.nuevaObra.personal
            val nueva = if (id == null) {
                actual + PersonalObra(
                    id = GeneradorId.nuevo(),
                    equipo = equipo,
                    categoria = categoria,
                    cantidad = cantidadSegura
                )
            } else {
                actual.map {
                    if (it.id == id) {
                        it.copy(
                            equipo = equipo,
                            categoria = categoria,
                            cantidad = cantidadSegura
                        )
                    } else {
                        it
                    }
                }
            }
            estado.copy(nuevaObra = estado.nuevaObra.copy(personal = nueva))
        }
    }

    fun quitarPersonalNuevaObra(id: Long) {
        _estado.update { estado ->
            estado.copy(
                nuevaObra = estado.nuevaObra.copy(
                    personal = estado.nuevaObra.personal.filterNot { it.id == id }
                )
            )
        }
    }

    fun guardarEquipamientoNuevaObra(
        id: Long?,
        nombre: String,
        tipo: TipoEquipamiento,
        cantidad: Int
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) return
        val cantidadSegura = cantidad.coerceIn(1, 99)

        _estado.update { estado ->
            val actual = estado.nuevaObra.equipamiento
            val nuevo = if (id == null) {
                actual + EquipamientoObra(
                    id = GeneradorId.nuevo(),
                    nombre = nombreLimpio,
                    tipo = tipo,
                    cantidad = cantidadSegura
                )
            } else {
                actual.map {
                    if (it.id == id) {
                        it.copy(
                            nombre = nombreLimpio,
                            tipo = tipo,
                            cantidad = cantidadSegura
                        )
                    } else {
                        it
                    }
                }
            }
            estado.copy(nuevaObra = estado.nuevaObra.copy(equipamiento = nuevo))
        }
    }

    fun quitarEquipamientoNuevaObra(id: Long) {
        _estado.update { estado ->
            estado.copy(
                nuevaObra = estado.nuevaObra.copy(
                    equipamiento = estado.nuevaObra.equipamiento.filterNot { it.id == id }
                )
            )
        }
    }

    fun guardarMaterialNuevaObra(
        id: Long?,
        nombre: String,
        unidad: UnidadMaterial,
        cantidad: Double,
        precioUnitario: Long
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty() || cantidad <= 0.0 || precioUnitario < 0L) return
        val cantidadSegura = cantidad.coerceAtMost(999_999.0)
        val precioSeguro = precioUnitario.coerceAtMost(999_999_999L)

        _estado.update { estado ->
            val actual = estado.nuevaObra.materiales
            val nuevo = if (id == null) {
                actual + MaterialObra(
                    id = GeneradorId.nuevo(),
                    nombre = nombreLimpio,
                    unidad = unidad,
                    cantidad = cantidadSegura,
                    precioUnitario = precioSeguro
                )
            } else {
                actual.map {
                    if (it.id == id) {
                        it.copy(
                            nombre = nombreLimpio,
                            unidad = unidad,
                            cantidad = cantidadSegura,
                            precioUnitario = precioSeguro
                        )
                    } else {
                        it
                    }
                }
            }
            estado.copy(nuevaObra = estado.nuevaObra.copy(materiales = nuevo))
        }
    }

    fun quitarMaterialNuevaObra(id: Long) {
        _estado.update { estado ->
            estado.copy(
                nuevaObra = estado.nuevaObra.copy(
                    materiales = estado.nuevaObra.materiales.filterNot { it.id == id }
                )
            )
        }
    }

    fun guardarNuevaObra() {
        val formulario = _estado.value.nuevaObra
        val nombre = formulario.nombre.trim()
        val fechaValida = fechaAMillisUTC(formulario.fecha) != null
        val inicio = horaAMinutos(formulario.horaInicio)
        val fin = horaAMinutos(formulario.horaFin)

        val nombreError = if (nombre.isEmpty()) "Escribe un nombre para la obra." else null
        val fechaError = if (!fechaValida) "Selecciona una fecha válida." else null
        val horarioError = when {
            inicio == null || fin == null ->
                "Selecciona la hora de inicio y la hora de fin."
            fin <= inicio ->
                "La hora de fin debe ser mayor que la hora de inicio."
            else -> null
        }

        if (nombreError != null || fechaError != null || horarioError != null) {
            _estado.update {
                it.copy(
                    nuevaObra = it.nuevaObra.copy(
                        nombreError = nombreError,
                        fechaError = fechaError,
                        horarioError = horarioError
                    )
                )
            }
            return
        }

        val id = repositorio.crearObra(
            nombre = nombre,
            fecha = formulario.fecha,
            horaInicio = formulario.horaInicio,
            horaFin = formulario.horaFin,
            ubicacion = formulario.ubicacion.trim().ifEmpty { null },
            personal = formulario.personal,
            equipamiento = formulario.equipamiento,
            materiales = formulario.materiales
        )

        _estado.update {
            it.copy(
                obraAbiertaId = id,
                pantalla = Pantalla.OBRA,
                nuevaObra = NuevaObraUiState()
            )
        }
    }

    // ---------------------------------------------------------------------
    // Personal y equipamiento de una obra existente
    // ---------------------------------------------------------------------

    fun guardarPersonalObra(
        id: Long?,
        equipo: String?,
        categoria: CategoriaPersonal,
        cantidad: Int
    ) {
        val obra = _estado.value.obraAbierta ?: return
        val cantidadSegura = cantidad.coerceIn(1, 99)
        val nueva = if (id == null) {
            obra.personal + PersonalObra(
                id = GeneradorId.nuevo(),
                equipo = equipo,
                categoria = categoria,
                cantidad = cantidadSegura
            )
        } else {
            obra.personal.map {
                if (it.id == id) {
                    it.copy(
                        equipo = equipo,
                        categoria = categoria,
                        cantidad = cantidadSegura
                    )
                } else {
                    it
                }
            }
        }
        repositorio.guardarPersonal(obra.id, nueva)
    }

    fun quitarPersonalObra(id: Long) {
        val obra = _estado.value.obraAbierta ?: return
        repositorio.guardarPersonal(obra.id, obra.personal.filterNot { it.id == id })
    }

    fun guardarEquipamientoObra(
        id: Long?,
        nombre: String,
        tipo: TipoEquipamiento,
        cantidad: Int
    ) {
        val obra = _estado.value.obraAbierta ?: return
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) return
        val cantidadSegura = cantidad.coerceIn(1, 99)

        val nuevo = if (id == null) {
            obra.equipamiento + EquipamientoObra(
                id = GeneradorId.nuevo(),
                nombre = nombreLimpio,
                tipo = tipo,
                cantidad = cantidadSegura
            )
        } else {
            obra.equipamiento.map {
                if (it.id == id) {
                    it.copy(
                        nombre = nombreLimpio,
                        tipo = tipo,
                        cantidad = cantidadSegura
                    )
                } else {
                    it
                }
            }
        }
        repositorio.guardarEquipamiento(obra.id, nuevo)
    }

    fun quitarEquipamientoObra(id: Long) {
        val obra = _estado.value.obraAbierta ?: return
        repositorio.guardarEquipamiento(obra.id, obra.equipamiento.filterNot { it.id == id })
    }

    fun guardarMaterialObra(
        id: Long?,
        nombre: String,
        unidad: UnidadMaterial,
        cantidad: Double,
        precioUnitario: Long
    ) {
        val obra = _estado.value.obraAbierta ?: return
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty() || cantidad <= 0.0 || precioUnitario < 0L) return
        val cantidadSegura = cantidad.coerceAtMost(999_999.0)
        val precioSeguro = precioUnitario.coerceAtMost(999_999_999L)

        val nuevos = if (id == null) {
            obra.materiales + MaterialObra(
                id = GeneradorId.nuevo(),
                nombre = nombreLimpio,
                unidad = unidad,
                cantidad = cantidadSegura,
                precioUnitario = precioSeguro
            )
        } else {
            obra.materiales.map {
                if (it.id == id) {
                    it.copy(
                        nombre = nombreLimpio,
                        unidad = unidad,
                        cantidad = cantidadSegura,
                        precioUnitario = precioSeguro
                    )
                } else {
                    it
                }
            }
        }
        repositorio.guardarMateriales(obra.id, nuevos)
    }

    fun quitarMaterialObra(id: Long) {
        val obra = _estado.value.obraAbierta ?: return
        repositorio.guardarMateriales(obra.id, obra.materiales.filterNot { it.id == id })
    }

    fun guardarConfiguracionCostos(configuracion: ConfiguracionCostos) {
        repositorio.guardarConfiguracion(configuracion)
    }

    // ---------------------------------------------------------------------
    // Cámara
    // ---------------------------------------------------------------------

    fun abrirCamara() {
        _estado.update { it.copy(camaraAbierta = true) }
    }

    fun cerrarCamara() {
        _estado.update { it.copy(camaraAbierta = false, destino = null) }
    }

    fun onFotoTomada(ruta: String) {
        agregarEntrada(
            Entry(id = GeneradorId.nuevo(), hora = horaActual(), rutaFoto = ruta)
        )
        _estado.update { it.copy(camaraAbierta = false) }
    }

    // ---------------------------------------------------------------------
    // Grabación de audio
    // ---------------------------------------------------------------------

    /** Prepara una entrada nueva (sin suceso destino) antes de pedir permisos. */
    fun prepararEntradaNueva() {
        _estado.update { it.copy(destino = null) }
    }

    /** Prepara un adjunto para un suceso existente antes de pedir permisos. */
    fun prepararAdjunto(sucesoId: Long) {
        _estado.update { it.copy(destino = sucesoId, sucesoElegido = null) }
    }

    fun iniciarGrabacion() {
        if (_estado.value.grabando) return
        if (grabador.iniciar()) {
            _estado.update { it.copy(grabando = true, segundosGrabando = 0) }
            temporizadorGrabacion?.cancel()
            temporizadorGrabacion = viewModelScope.launch {
                while (isActive) {
                    delay(1000)
                    _estado.update { it.copy(segundosGrabando = it.segundosGrabando + 1) }
                }
            }
        } else {
            mostrarError("No se pudo iniciar la grabación")
        }
    }

    fun detenerGrabacion() {
        if (!_estado.value.grabando) return
        val ruta = grabador.detener()
        terminarTemporizador()
        _estado.update { it.copy(grabando = false, segundosGrabando = 0) }

        if (ruta != null) {
            agregarEntrada(
                Entry(id = GeneradorId.nuevo(), hora = horaActual(), rutaAudio = ruta)
            )
        } else {
            mostrarError("La grabación fue muy corta")
        }
    }

    fun cancelarGrabacion() {
        if (!_estado.value.grabando) return
        grabador.cancelar()
        terminarTemporizador()
        _estado.update { it.copy(grabando = false, segundosGrabando = 0, destino = null) }
    }

    private fun terminarTemporizador() {
        temporizadorGrabacion?.cancel()
        temporizadorGrabacion = null
    }

    // ---------------------------------------------------------------------
    // Notas de texto
    // ---------------------------------------------------------------------

    fun abrirNotaNueva() {
        _estado.update {
            it.copy(destino = null, mostrarDialogoNota = true, textoNota = "")
        }
    }

    fun abrirNotaParaAdjuntar(sucesoId: Long) {
        _estado.update {
            it.copy(
                destino = sucesoId,
                sucesoElegido = null,
                mostrarDialogoNota = true,
                textoNota = ""
            )
        }
    }

    fun actualizarTextoNota(texto: String) {
        _estado.update { it.copy(textoNota = texto) }
    }

    fun guardarNota() {
        val texto = _estado.value.textoNota.trim()
        if (texto.isNotEmpty()) {
            agregarEntrada(
                Entry(id = GeneradorId.nuevo(), hora = horaActual(), texto = texto)
            )
        }
        cerrarDialogoNota()
    }

    fun cerrarDialogoNota() {
        _estado.update { it.copy(mostrarDialogoNota = false, textoNota = "", destino = null) }
    }

    // ---------------------------------------------------------------------
    // Menú de adjuntar y nombre de la obra
    // ---------------------------------------------------------------------

    fun seleccionarSuceso(id: Long) {
        _estado.update { it.copy(sucesoElegido = id, destino = null) }
    }

    fun cerrarMenuAdjuntar() {
        _estado.update { it.copy(sucesoElegido = null) }
    }

    fun abrirDialogoRenombrar() {
        _estado.update {
            it.copy(
                mostrarDialogoRenombrar = true,
                nombreEditado = it.obraAbierta?.nombre.orEmpty()
            )
        }
    }

    fun actualizarNombreEditado(nombre: String) {
        _estado.update { it.copy(nombreEditado = nombre) }
    }

    fun guardarNombre() {
        val estado = _estado.value
        val nombre = estado.nombreEditado.trim()
        val obraId = estado.obraAbiertaId
        if (nombre.isNotEmpty() && obraId != null) {
            repositorio.renombrar(obraId, nombre)
        }
        _estado.update { it.copy(mostrarDialogoRenombrar = false) }
    }

    fun cerrarDialogoRenombrar() {
        _estado.update { it.copy(mostrarDialogoRenombrar = false) }
    }

    // ---------------------------------------------------------------------
    // Mensajes
    // ---------------------------------------------------------------------

    fun mostrarError(mensaje: String) {
        _estado.update { it.copy(destino = null, mensaje = mensaje) }
    }

    fun consumirMensaje() {
        _estado.update { it.copy(mensaje = null) }
    }

    // ---------------------------------------------------------------------
    // Internos
    // ---------------------------------------------------------------------

    /** Guarda la entrada como adjunto del suceso elegido o como suceso nuevo. */
    private fun agregarEntrada(entrada: Entry) {
        val estado = _estado.value
        val obraId = estado.obraAbiertaId ?: return
        val destino = estado.destino
        if (destino == null) {
            repositorio.nuevoSuceso(obraId, entrada)
        } else {
            repositorio.adjuntar(obraId, destino, entrada)
        }
        _estado.update { it.copy(destino = null) }
    }

    override fun onCleared() {
        terminarTemporizador()
        grabador.cancelar()
        super.onCleared()
    }
}
