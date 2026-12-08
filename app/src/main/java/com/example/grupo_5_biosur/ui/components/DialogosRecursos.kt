package com.example.grupo_5_biosur.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.data.model.equiposTrabajoSugeridos
import com.example.grupo_5_biosur.util.doubleATexto
import com.example.grupo_5_biosur.util.textoADouble
import com.example.grupo_5_biosur.util.textoALong

/** Diálogo para agregar o editar una fila de personal de la obra. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoPersonal(
    inicial: PersonalObra? = null,
    onDismiss: () -> Unit,
    onConfirm: (equipo: String?, categoria: CategoriaPersonal, cantidad: Int) -> Unit
) {
    val equipoInicial = inicial?.equipo
    var categoria by remember(inicial) {
        mutableStateOf(inicial?.categoria ?: CategoriaPersonal.AYUDANTE)
    }
    var cantidad by remember(inicial) { mutableStateOf(inicial?.cantidad ?: 1) }
    var equipoSeleccionado by remember(inicial) { mutableStateOf(equipoInicial) }
    var usarOtro by remember(inicial) {
        mutableStateOf(equipoInicial != null && equipoInicial !in equiposTrabajoSugeridos)
    }
    var equipoOtro by remember(inicial) {
        mutableStateOf(
            if (equipoInicial != null && equipoInicial !in equiposTrabajoSugeridos) {
                equipoInicial
            } else {
                ""
            }
        )
    }

    val equipoFinal = if (usarOtro) equipoOtro.trim().ifEmpty { null } else equipoSeleccionado
    val puedeConfirmar = !usarOtro || equipoOtro.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (inicial == null) "Agregar personal" else "Editar personal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Equipo de trabajo", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        equiposTrabajoSugeridos.forEach { equipo ->
                            FilterChip(
                                selected = !usarOtro && equipoSeleccionado == equipo,
                                onClick = {
                                    equipoSeleccionado = equipo
                                    usarOtro = false
                                },
                                label = { Text(equipo) }
                            )
                        }
                        FilterChip(
                            selected = !usarOtro && equipoSeleccionado == null,
                            onClick = {
                                equipoSeleccionado = null
                                usarOtro = false
                            },
                            label = { Text("Sin equipo") }
                        )
                        FilterChip(
                            selected = usarOtro,
                            onClick = { usarOtro = true },
                            label = { Text("Otro") }
                        )
                    }
                    if (usarOtro) {
                        OutlinedTextField(
                            value = equipoOtro,
                            onValueChange = { equipoOtro = it },
                            label = { Text("Nombre del equipo") },
                            singleLine = true,
                            isError = equipoOtro.isBlank(),
                            supportingText = if (equipoOtro.isBlank()) {
                                { Text("Escribe un nombre o elige Sin equipo.") }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Categoría", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoriaPersonal.entries.forEach { opcion ->
                            FilterChip(
                                selected = categoria == opcion,
                                onClick = { categoria = opcion },
                                label = { Text(opcion.etiqueta) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cantidad", style = MaterialTheme.typography.labelLarge)
                    SelectorCantidad(
                        cantidad = cantidad,
                        onCambio = { cantidad = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(equipoFinal, categoria, cantidad) },
                enabled = puedeConfirmar
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

/** Diálogo para agregar o editar un equipo, herramienta o vehículo. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoEquipamiento(
    inicial: EquipamientoObra? = null,
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, tipo: TipoEquipamiento, cantidad: Int) -> Unit
) {
    var nombre by remember(inicial) { mutableStateOf(inicial?.nombre.orEmpty()) }
    var tipo by remember(inicial) { mutableStateOf(inicial?.tipo) }
    var cantidad by remember(inicial) { mutableStateOf(inicial?.cantidad ?: 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (inicial == null) "Agregar equipamiento" else "Editar equipamiento") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = nombre.isBlank(),
                    supportingText = if (nombre.isBlank()) {
                        { Text("Escribe un nombre.") }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tipo", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TipoEquipamiento.entries.forEach { opcion ->
                            FilterChip(
                                selected = tipo == opcion,
                                onClick = { tipo = opcion },
                                label = { Text(opcion.etiqueta) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cantidad", style = MaterialTheme.typography.labelLarge)
                    SelectorCantidad(
                        cantidad = cantidad,
                        onCambio = { cantidad = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { tipo?.let { onConfirm(nombre.trim(), it, cantidad) } },
                enabled = nombre.isNotBlank() && tipo != null
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

/** Diálogo para agregar o editar un material con su cantidad y precio unitario. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoMaterial(
    inicial: MaterialObra? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        nombre: String,
        unidad: UnidadMaterial,
        cantidad: Double,
        precioUnitario: Long
    ) -> Unit
) {
    var nombre by remember(inicial) { mutableStateOf(inicial?.nombre.orEmpty()) }
    var unidad by remember(inicial) { mutableStateOf(inicial?.unidad ?: UnidadMaterial.UNIDAD) }
    var cantidadTexto by remember(inicial) {
        mutableStateOf(inicial?.let { doubleATexto(it.cantidad) }.orEmpty())
    }
    var precioTexto by remember(inicial) {
        mutableStateOf(inicial?.precioUnitario?.toString().orEmpty())
    }

    val cantidad = textoADouble(cantidadTexto)
    val precio = textoALong(precioTexto)
    val puedeConfirmar =
        nombre.isNotBlank() && cantidad != null && cantidad > 0.0 && precio != null && precio >= 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (inicial == null) "Agregar material" else "Editar material") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    placeholder = { Text("Cemento, fierro, hormigón…") },
                    singleLine = true,
                    isError = nombre.isBlank(),
                    supportingText = if (nombre.isBlank()) {
                        { Text("Escribe un nombre.") }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Unidad", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UnidadMaterial.entries.forEach { opcion ->
                            FilterChip(
                                selected = unidad == opcion,
                                onClick = { unidad = opcion },
                                label = { Text(opcion.etiqueta) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { cantidadTexto = it },
                    label = { Text("Cantidad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = cantidadTexto.isNotBlank() && (cantidad == null || cantidad <= 0.0),
                    supportingText = if (cantidadTexto.isNotBlank() && (cantidad == null || cantidad <= 0.0)) {
                        { Text("Escribe una cantidad mayor que 0.") }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = precioTexto,
                    onValueChange = { precioTexto = it },
                    label = { Text("Precio por ${unidad.etiqueta.lowercase()}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = precioTexto.isNotBlank() && (precio == null || precio < 0L),
                    supportingText = if (precioTexto.isNotBlank() && (precio == null || precio < 0L)) {
                        { Text("Escribe un precio en pesos.") }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "El precio se escribe en pesos chilenos, sin puntos ni símbolos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cantidadValida = cantidad ?: return@TextButton
                    val precioValido = precio ?: return@TextButton
                    onConfirm(nombre.trim(), unidad, cantidadValida, precioValido)
                },
                enabled = puedeConfirmar
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun SelectorCantidad(cantidad: Int, onCambio: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(
            onClick = { onCambio((cantidad - 1).coerceAtLeast(1)) },
            enabled = cantidad > 1
        ) { Text("−") }
        Text(
            text = cantidad.toString(),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        OutlinedButton(
            onClick = { onCambio((cantidad + 1).coerceAtMost(99)) }
        ) { Text("+") }
    }
}
