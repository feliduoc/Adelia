package com.example.grupo_5_biosur.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.util.doubleATexto
import com.example.grupo_5_biosur.util.formatoCLP

/** Lista editable de personal, agrupada por equipo de trabajo. */
@Composable
fun ListaPersonal(
    personal: List<PersonalObra>,
    onEditar: (PersonalObra) -> Unit,
    onQuitar: (PersonalObra) -> Unit,
    modifier: Modifier = Modifier
) {
    if (personal.isEmpty()) {
        ListaVacia("Sin personal registrado", modifier)
        return
    }

    val grupos = personal
        .groupBy { it.equipo ?: "Sin equipo" }
        .toList()
        .sortedWith(compareBy({ it.first == "Sin equipo" }, { it.first }))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        grupos.forEach { (equipo, filas) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(equipo, style = MaterialTheme.typography.titleSmall)
                filas.forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fila.categoria.etiqueta,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "×${fila.cantidad}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        BotonesFila(
                            entidad = "personal",
                            onEditar = { onEditar(fila) },
                            onQuitar = { onQuitar(fila) }
                        )
                    }
                }
            }
        }
    }
}

/** Lista editable de materiales de la obra con su costo estimado. */
@Composable
fun ListaMateriales(
    materiales: List<MaterialObra>,
    onEditar: (MaterialObra) -> Unit,
    onQuitar: (MaterialObra) -> Unit,
    modifier: Modifier = Modifier
) {
    if (materiales.isEmpty()) {
        ListaVacia("Sin materiales registrados", modifier)
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        materiales.forEach { material ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(material.nombre, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${doubleATexto(material.cantidad)} ${material.unidad.etiqueta} · " +
                            "${formatoCLP(material.precioUnitario)} c/u",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = formatoCLP(
                        (material.cantidad * material.precioUnitario).toLong()
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                BotonesFila(
                    entidad = "material",
                    onEditar = { onEditar(material) },
                    onQuitar = { onQuitar(material) }
                )
            }
        }
    }
}

@Composable
fun ListaEquipamiento(
    equipamiento: List<EquipamientoObra>,
    onEditar: (EquipamientoObra) -> Unit,
    onQuitar: (EquipamientoObra) -> Unit,
    modifier: Modifier = Modifier
) {
    if (equipamiento.isEmpty()) {
        ListaVacia("Sin equipamiento registrado", modifier)
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        equipamiento.forEach { equipo ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(equipo.nombre, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${equipo.tipo.etiqueta} · ×${equipo.cantidad}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    equipo.observacion?.let { observacion ->
                        Text(
                            text = observacion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
                BotonesFila(
                    entidad = "equipamiento",
                    onEditar = { onEditar(equipo) },
                    onQuitar = { onQuitar(equipo) }
                )
            }
        }
    }
}

@Composable
private fun ListaVacia(texto: String, modifier: Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        modifier = modifier
    )
}

@Composable
private fun BotonesFila(
    entidad: String,
    onEditar: () -> Unit,
    onQuitar: () -> Unit
) {
    IconButton(onClick = onEditar) {
        Icon(Icons.Default.Edit, contentDescription = "Editar $entidad")
    }
    IconButton(onClick = onQuitar) {
        Icon(Icons.Default.Delete, contentDescription = "Eliminar $entidad")
    }
}
