package com.example.grupo_5_biosur.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.ui.components.DialogoEquipamiento
import com.example.grupo_5_biosur.ui.components.DialogoMaterial
import com.example.grupo_5_biosur.ui.components.DialogoPersonal
import com.example.grupo_5_biosur.ui.components.ListaEquipamiento
import com.example.grupo_5_biosur.ui.components.ListaMateriales
import com.example.grupo_5_biosur.ui.components.ListaPersonal
import com.example.grupo_5_biosur.ui.state.NuevaObraUiState
import com.example.grupo_5_biosur.util.fechaAMillisUTC
import com.example.grupo_5_biosur.util.fechaCorta
import com.example.grupo_5_biosur.util.formatoCLP
import com.example.grupo_5_biosur.util.millisUTCaClave
import java.util.Locale

/** Formulario para crear una obra: nombre, fecha, horario y ubicación. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaObraScreen(
    estado: NuevaObraUiState,
    onNombreChange: (String) -> Unit,
    onFechaChange: (String) -> Unit,
    onHoraInicioChange: (String) -> Unit,
    onHoraFinChange: (String) -> Unit,
    onUbicacionChange: (String) -> Unit,
    onObtenerUbicacion: () -> Unit,
    onErrorUbicacion: (String) -> Unit,
    obteniendoUbicacion: Boolean,
    onGuardarPersonal: (Long?, String?, CategoriaPersonal, Int) -> Unit,
    onQuitarPersonal: (Long) -> Unit,
    onGuardarEquipamiento: (Long?, String, TipoEquipamiento, Int) -> Unit,
    onQuitarEquipamiento: (Long) -> Unit,
    onGuardarMaterial: (Long?, String, UnidadMaterial, Double, Long) -> Unit,
    onQuitarMaterial: (Long) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarFecha by remember { mutableStateOf(false) }
    var mostrarHoraInicio by remember { mutableStateOf(false) }
    var mostrarHoraFin by remember { mutableStateOf(false) }
    var mostrarDialogoPersonal by remember { mutableStateOf(false) }
    var personalEnEdicion by remember { mutableStateOf<PersonalObra?>(null) }
    var mostrarDialogoEquipamiento by remember { mutableStateOf(false) }
    var equipamientoEnEdicion by remember { mutableStateOf<EquipamientoObra?>(null) }
    var mostrarDialogoMaterial by remember { mutableStateOf(false) }
    var materialEnEdicion by remember { mutableStateOf<MaterialObra?>(null) }

    val contexto = LocalContext.current
    val lanzadorPermisosUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            onObtenerUbicacion()
        } else {
            onErrorUbicacion("Se necesita el permiso de ubicación para usar el GPS")
        }
    }

    fun pedirUbicacion() {
        val fino = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val grueso = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fino || grueso) {
            onObtenerUbicacion()
        } else {
            lanzadorPermisosUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Nueva obra") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = estado.nombre,
                onValueChange = onNombreChange,
                label = { Text("Nombre de la obra") },
                singleLine = true,
                isError = estado.nombreError != null,
                supportingText = textoDeApoyo(estado.nombreError),
                modifier = Modifier.fillMaxWidth()
            )

            CampoSelector(
                etiqueta = "Fecha",
                valor = if (estado.fecha.isBlank()) "" else fechaCorta(estado.fecha),
                icono = Icons.Default.DateRange,
                error = estado.fechaError,
                onClick = { mostrarFecha = true }
            )

            CampoSelector(
                etiqueta = "Hora de inicio",
                valor = estado.horaInicio,
                icono = null,
                error = null,
                onClick = { mostrarHoraInicio = true }
            )

            CampoSelector(
                etiqueta = "Hora de fin",
                valor = estado.horaFin,
                icono = null,
                error = estado.horarioError,
                onClick = { mostrarHoraFin = true }
            )

            val latitud = estado.latitud
            val longitud = estado.longitud
            OutlinedTextField(
                value = estado.ubicacion,
                onValueChange = onUbicacionChange,
                label = { Text("Ubicación") },
                placeholder = { Text("Escribe una referencia o usa el GPS") },
                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                trailingIcon = {
                    if (obteniendoUbicacion) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = { pedirUbicacion() }) {
                            Icon(
                                Icons.Default.MyLocation,
                                contentDescription = "Usar mi ubicación GPS"
                            )
                        }
                    }
                },
                supportingText = {
                    Text(
                        if (latitud != null && longitud != null) {
                            String.format(
                                Locale.US,
                                "GPS: %.5f, %.5f",
                                latitud,
                                longitud
                            )
                        } else {
                            "Toca el ícono para obtener tu ubicación"
                        }
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Equipos y personal", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${estado.personal.sumOf { it.cantidad }} personas",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                TextButton(
                    onClick = {
                        personalEnEdicion = null
                        mostrarDialogoPersonal = true
                    }
                ) { Text("Agregar") }
            }

            ListaPersonal(
                personal = estado.personal,
                onEditar = {
                    personalEnEdicion = it
                    mostrarDialogoPersonal = true
                },
                onQuitar = { onQuitarPersonal(it.id) }
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Equipamiento", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${estado.equipamiento.sumOf { it.cantidad }} unidades",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                TextButton(
                    onClick = {
                        equipamientoEnEdicion = null
                        mostrarDialogoEquipamiento = true
                    }
                ) { Text("Agregar") }
            }

            ListaEquipamiento(
                equipamiento = estado.equipamiento,
                onEditar = {
                    equipamientoEnEdicion = it
                    mostrarDialogoEquipamiento = true
                },
                onQuitar = { onQuitarEquipamiento(it.id) }
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Materiales", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (estado.materiales.isEmpty()) {
                            "Sin materiales"
                        } else {
                            val total = estado.materiales
                                .sumOf { (it.cantidad * it.precioUnitario).toLong() }
                            "${estado.materiales.size} materiales · ${formatoCLP(total)}"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                TextButton(
                    onClick = {
                        materialEnEdicion = null
                        mostrarDialogoMaterial = true
                    }
                ) { Text("Agregar") }
            }

            ListaMateriales(
                materiales = estado.materiales,
                onEditar = {
                    materialEnEdicion = it
                    mostrarDialogoMaterial = true
                },
                onQuitar = { onQuitarMaterial(it.id) }
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onGuardar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar obra")
            }
        }
    }

    if (mostrarFecha) {
        val selector = rememberDatePickerState(
            initialSelectedDateMillis = fechaAMillisUTC(estado.fecha)
        )
        DatePickerDialog(
            onDismissRequest = { mostrarFecha = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selector.selectedDateMillis?.let { onFechaChange(millisUTCaClave(it)) }
                        mostrarFecha = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarFecha = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = selector)
        }
    }

    if (mostrarHoraInicio) {
        SelectorHora(
            horaInicial = estado.horaInicio.ifBlank { "08:00" },
            onDismiss = { mostrarHoraInicio = false },
            onConfirm = {
                onHoraInicioChange(it)
                mostrarHoraInicio = false
            }
        )
    }

    if (mostrarHoraFin) {
        SelectorHora(
            horaInicial = estado.horaFin.ifBlank { "17:00" },
            onDismiss = { mostrarHoraFin = false },
            onConfirm = {
                onHoraFinChange(it)
                mostrarHoraFin = false
            }
        )
    }

    if (mostrarDialogoPersonal) {
        DialogoPersonal(
            inicial = personalEnEdicion,
            onDismiss = { mostrarDialogoPersonal = false },
            onConfirm = { equipo, categoria, cantidad ->
                onGuardarPersonal(personalEnEdicion?.id, equipo, categoria, cantidad)
                mostrarDialogoPersonal = false
            }
        )
    }

    if (mostrarDialogoEquipamiento) {
        DialogoEquipamiento(
            inicial = equipamientoEnEdicion,
            onDismiss = { mostrarDialogoEquipamiento = false },
            onConfirm = { nombre, tipo, cantidad ->
                onGuardarEquipamiento(equipamientoEnEdicion?.id, nombre, tipo, cantidad)
                mostrarDialogoEquipamiento = false
            }
        )
    }

    if (mostrarDialogoMaterial) {
        DialogoMaterial(
            inicial = materialEnEdicion,
            onDismiss = { mostrarDialogoMaterial = false },
            onConfirm = { nombre, unidad, cantidad, precio ->
                onGuardarMaterial(materialEnEdicion?.id, nombre, unidad, cantidad, precio)
                mostrarDialogoMaterial = false
            }
        )
    }
}

@Composable
private fun textoDeApoyo(error: String?): (@Composable () -> Unit)? =
    error?.let { mensaje -> { Text(mensaje) } }

/** Campo de solo lectura que abre un selector al tocarlo. */
@Composable
private fun CampoSelector(
    etiqueta: String,
    valor: String,
    icono: ImageVector?,
    error: String?,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            isError = error != null,
            supportingText = textoDeApoyo(error),
            leadingIcon = icono?.let { vector -> { Icon(vector, contentDescription = null) } },
            trailingIcon = {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClick = onClick)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorHora(
    horaInicial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val partes = horaInicial.split(":")
    val estadoSelector = rememberTimePickerState(
        initialHour = partes.getOrNull(0)?.toIntOrNull() ?: 8,
        initialMinute = partes.getOrNull(1)?.toIntOrNull() ?: 0,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Selecciona la hora") },
        text = { TimePicker(state = estadoSelector) },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        String.format(
                            Locale.US,
                            "%02d:%02d",
                            estadoSelector.hour,
                            estadoSelector.minute
                        )
                    )
                }
            ) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
