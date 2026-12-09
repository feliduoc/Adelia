package com.example.grupo_5_biosur.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.grupo_5_biosur.ui.screens.CamaraScreen
import com.example.grupo_5_biosur.ui.screens.ConfiguracionCostosScreen
import com.example.grupo_5_biosur.ui.screens.GestionObraScreen
import com.example.grupo_5_biosur.ui.screens.InformeObraScreen
import com.example.grupo_5_biosur.ui.screens.NuevaObraScreen
import com.example.grupo_5_biosur.ui.screens.ObraScreen
import com.example.grupo_5_biosur.ui.screens.ObrasScreen
import com.example.grupo_5_biosur.ui.screens.PostsScreen
import com.example.grupo_5_biosur.ui.state.Pantalla
import com.example.grupo_5_biosur.ui.viewmodel.AdeliaViewModel
import com.example.grupo_5_biosur.util.fechaLarga

private fun tienePermiso(contexto: Context, permiso: String): Boolean =
    ContextCompat.checkSelfPermission(contexto, permiso) == PackageManager.PERMISSION_GRANTED

/** Orden aproximado de las pantallas para animar el avance o el retroceso. */
private fun ordenPantalla(pantalla: Pantalla): Int = when (pantalla) {
    Pantalla.OBRAS -> 0
    Pantalla.OBRA -> 1
    Pantalla.NUEVA_OBRA -> 1
    Pantalla.POSTS -> 2
    Pantalla.GESTION_OBRA -> 2
    Pantalla.INFORME -> 2
    Pantalla.CONFIGURACION_COSTOS -> 3
}

@Composable
fun AdeliaApp(viewModel: AdeliaViewModel) {
    val contexto = LocalContext.current
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    BackHandler(enabled = !estado.camaraAbierta && estado.pantalla != Pantalla.OBRAS) {
        when (estado.pantalla) {
            Pantalla.NUEVA_OBRA -> viewModel.cancelarNuevaObra()
            Pantalla.GESTION_OBRA -> viewModel.volverAObra()
            Pantalla.INFORME -> viewModel.volverAObra()
            Pantalla.CONFIGURACION_COSTOS -> viewModel.volverAInforme()
            Pantalla.POSTS -> viewModel.volverDePosts()
            else -> viewModel.verObras()
        }
    }

    // Mensajes de una sola vez (errores de permisos, grabación, etc.)
    LaunchedEffect(estado.mensaje) {
        val mensaje = estado.mensaje ?: return@LaunchedEffect
        Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show()
        viewModel.consumirMensaje()
    }

    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            viewModel.abrirCamara()
        } else {
            viewModel.mostrarError("Se necesita el permiso de cámara para tomar fotos")
        }
    }

    val permisoAudio = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            viewModel.iniciarGrabacion()
        } else {
            viewModel.mostrarError("Se necesita el permiso de micrófono para grabar")
        }
    }

    fun abrirCamara() {
        if (tienePermiso(contexto, Manifest.permission.CAMERA)) {
            viewModel.abrirCamara()
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    fun abrirMicrofono() {
        if (tienePermiso(contexto, Manifest.permission.RECORD_AUDIO)) {
            viewModel.iniciarGrabacion()
        } else {
            permisoAudio.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val obra = estado.obraAbierta

    if (estado.camaraAbierta) {
        CamaraScreen(
            onFotoTomada = viewModel::onFotoTomada,
            onCerrar = viewModel::cerrarCamara
        )
    } else {
        AnimatedContent(
            targetState = estado.pantalla,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if (initialState == Pantalla.NUEVA_OBRA || targetState == Pantalla.NUEVA_OBRA) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val avanzando = ordenPantalla(targetState) >= ordenPantalla(initialState)
                    val signo = if (avanzando) 1 else -1
                    (fadeIn(tween(220)) +
                        slideInHorizontally(tween(260)) { ancho -> signo * ancho / 10 }) togetherWith
                        (fadeOut(tween(150)) +
                            slideOutHorizontally(tween(200)) { ancho -> -signo * ancho / 10 })
                }
            },
            label = "pantalla"
        ) { pantalla ->
            when (pantalla) {
                Pantalla.NUEVA_OBRA -> {
                    NuevaObraScreen(
                        estado = estado.nuevaObra,
                        onNombreChange = viewModel::actualizarNombreNuevaObra,
                        onFechaChange = viewModel::actualizarFechaNuevaObra,
                        onHoraInicioChange = viewModel::actualizarHoraInicioNuevaObra,
                        onHoraFinChange = viewModel::actualizarHoraFinNuevaObra,
                        onUbicacionChange = viewModel::actualizarUbicacionNuevaObra,
                        onObtenerUbicacion = viewModel::obtenerUbicacionNuevaObra,
                        onErrorUbicacion = viewModel::mostrarError,
                        obteniendoUbicacion = estado.obteniendoUbicacion,
                        onGuardarPersonal = viewModel::guardarPersonalNuevaObra,
                        onQuitarPersonal = viewModel::quitarPersonalNuevaObra,
                        onGuardarEquipamiento = viewModel::guardarEquipamientoNuevaObra,
                        onQuitarEquipamiento = viewModel::quitarEquipamientoNuevaObra,
                        onGuardarMaterial = viewModel::guardarMaterialNuevaObra,
                        onQuitarMaterial = viewModel::quitarMaterialNuevaObra,
                        onGuardar = viewModel::guardarNuevaObra,
                        onCancelar = viewModel::cancelarNuevaObra
                    )
                }

                Pantalla.GESTION_OBRA -> {
                    if (obra != null) {
                        GestionObraScreen(
                            personal = obra.personal,
                            equipamiento = obra.equipamiento,
                            materiales = obra.materiales,
                            onVolver = viewModel::volverAObra,
                            onGuardarPersonal = viewModel::guardarPersonalObra,
                            onQuitarPersonal = viewModel::quitarPersonalObra,
                            onGuardarEquipamiento = viewModel::guardarEquipamientoObra,
                            onQuitarEquipamiento = viewModel::quitarEquipamientoObra,
                            onGuardarMaterial = viewModel::guardarMaterialObra,
                            onQuitarMaterial = viewModel::quitarMaterialObra
                        )
                    }
                }

                Pantalla.CONFIGURACION_COSTOS -> {
                    ConfiguracionCostosScreen(
                        configuracion = estado.configuracionCostos,
                        onVolver = viewModel::volverAInforme,
                        onGuardar = { configuracion ->
                            viewModel.guardarConfiguracionCostos(configuracion)
                            viewModel.volverAInforme()
                        }
                    )
                }

                Pantalla.INFORME -> {
                    if (obra != null) {
                        InformeObraScreen(
                            obra = obra,
                            configuracion = estado.configuracionCostos,
                            onVolver = viewModel::volverAObra,
                            onAjustarCalculo = viewModel::abrirConfiguracionCostos
                        )
                    }
                }

                Pantalla.OBRA -> {
                    if (obra != null) {
                        ObraScreen(
                            nombre = obra.nombre,
                            fecha = fechaLarga(obra.fecha),
                            horaInicio = obra.horaInicio,
                            horaFin = obra.horaFin,
                            ubicacion = obra.ubicacion,
                            latitud = obra.latitud,
                            longitud = obra.longitud,
                            personal = obra.personal,
                            equipamiento = obra.equipamiento,
                            materiales = obra.materiales,
                            sucesos = obra.sucesos,
                            onRecursos = viewModel::abrirGestionObra,
                            onInforme = viewModel::abrirInforme,
                            onSucesoClick = viewModel::seleccionarSuceso,
                            onRenombrar = viewModel::abrirDialogoRenombrar,
                            onVerObras = viewModel::verObras,
                            grabando = estado.grabando,
                            segundosGrabando = estado.segundosGrabando,
                            onMicrofono = {
                                viewModel.prepararEntradaNueva()
                                abrirMicrofono()
                            },
                            onCamara = {
                                viewModel.prepararEntradaNueva()
                                abrirCamara()
                            },
                            onTeclado = viewModel::abrirNotaNueva,
                            onDetenerGrabacion = viewModel::detenerGrabacion,
                            onCancelarGrabacion = viewModel::cancelarGrabacion
                        )
                    }
                }

                Pantalla.POSTS -> {
                    PostsScreen(onVolver = viewModel::volverDePosts)
                }

                Pantalla.OBRAS -> {
                    ObrasScreen(
                        obras = estado.obras,
                        onAbrir = viewModel::abrirObra,
                        onNuevaObra = viewModel::abrirFormularioNuevaObra,
                        onGenerarInforme = viewModel::abrirInformeDeObra,
                        onVerPosts = viewModel::verPosts,
                        onVolverAObra = if (estado.obraAbierta != null) {
                            viewModel::volverAObra
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }

    // Cuadro para cambiar el nombre de la obra
    if (estado.mostrarDialogoRenombrar) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogoRenombrar,
            title = { Text("Nombre de la obra") },
            text = {
                OutlinedTextField(
                    value = estado.nombreEditado,
                    onValueChange = viewModel::actualizarNombreEditado,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::guardarNombre) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cerrarDialogoRenombrar) { Text("Cancelar") }
            }
        )
    }

    // Menú para adjuntar algo a un suceso
    estado.sucesoElegido?.let { id ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarMenuAdjuntar,
            title = { Text("Adjuntar a este suceso") },
            text = {
                Column {
                    Text(
                        "Lo que agregues quedará conectado a esta entrada.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    OpcionAdjuntar(Icons.Default.CameraAlt, "Agregar foto") {
                        viewModel.prepararAdjunto(id)
                        abrirCamara()
                    }
                    OpcionAdjuntar(Icons.Default.Mic, "Agregar nota de voz") {
                        viewModel.prepararAdjunto(id)
                        abrirMicrofono()
                    }
                    OpcionAdjuntar(Icons.Default.Keyboard, "Agregar nota de texto") {
                        viewModel.abrirNotaParaAdjuntar(id)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = viewModel::cerrarMenuAdjuntar) { Text("Cancelar") }
            }
        )
    }

    // Cuadro para escribir una nota de texto
    if (estado.mostrarDialogoNota) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogoNota,
            title = {
                Text(if (estado.destino == null) "Nueva nota de texto" else "Nota para este suceso")
            },
            text = {
                OutlinedTextField(
                    value = estado.textoNota,
                    onValueChange = viewModel::actualizarTextoNota,
                    placeholder = { Text("Escribe lo que ocurrió…") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::guardarNota) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cerrarDialogoNota) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun OpcionAdjuntar(icono: ImageVector, texto: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}
