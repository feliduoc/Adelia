package com.example.grupo_5_biosur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.example.grupo_5_biosur.util.formatoCLP

/** Administra el personal y el equipamiento de una obra ya creada. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionObraScreen(
    personal: List<PersonalObra>,
    equipamiento: List<EquipamientoObra>,
    materiales: List<MaterialObra>,
    onVolver: () -> Unit,
    onGuardarPersonal: (Long?, String?, CategoriaPersonal, Int) -> Unit,
    onQuitarPersonal: (Long) -> Unit,
    onGuardarEquipamiento: (Long?, String, TipoEquipamiento, Int) -> Unit,
    onQuitarEquipamiento: (Long) -> Unit,
    onGuardarMaterial: (Long?, String, UnidadMaterial, Double, Long) -> Unit,
    onQuitarMaterial: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarDialogoPersonal by remember { mutableStateOf(false) }
    var personalEnEdicion by remember { mutableStateOf<PersonalObra?>(null) }
    var mostrarDialogoEquipamiento by remember { mutableStateOf(false) }
    var equipamientoEnEdicion by remember { mutableStateOf<EquipamientoObra?>(null) }
    var mostrarDialogoMaterial by remember { mutableStateOf(false) }
    var materialEnEdicion by remember { mutableStateOf<MaterialObra?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Equipos y personal") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SeccionPersonal(
                    personal = personal,
                    onAgregar = {
                        personalEnEdicion = null
                        mostrarDialogoPersonal = true
                    },
                    onEditar = {
                        personalEnEdicion = it
                        mostrarDialogoPersonal = true
                    },
                    onQuitar = { onQuitarPersonal(it.id) }
                )
            }
            item {
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                SeccionEquipamiento(
                    equipamiento = equipamiento,
                    onAgregar = {
                        equipamientoEnEdicion = null
                        mostrarDialogoEquipamiento = true
                    },
                    onEditar = {
                        equipamientoEnEdicion = it
                        mostrarDialogoEquipamiento = true
                    },
                    onQuitar = { onQuitarEquipamiento(it.id) }
                )
            }
            item {
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                SeccionMateriales(
                    materiales = materiales,
                    onAgregar = {
                        materialEnEdicion = null
                        mostrarDialogoMaterial = true
                    },
                    onEditar = {
                        materialEnEdicion = it
                        mostrarDialogoMaterial = true
                    },
                    onQuitar = { onQuitarMaterial(it.id) }
                )
            }
        }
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
private fun SeccionPersonal(
    personal: List<PersonalObra>,
    onAgregar: () -> Unit,
    onEditar: (PersonalObra) -> Unit,
    onQuitar: (PersonalObra) -> Unit
) {
    Column(
        modifier = Modifier.animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Personal", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${personal.sumOf { it.cantidad }} personas",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onAgregar) { Text("Agregar") }
        }
        ListaPersonal(
            personal = personal,
            onEditar = onEditar,
            onQuitar = onQuitar
        )
    }
}

@Composable
private fun SeccionMateriales(
    materiales: List<MaterialObra>,
    onAgregar: () -> Unit,
    onEditar: (MaterialObra) -> Unit,
    onQuitar: (MaterialObra) -> Unit
) {
    val total = materiales.sumOf { (it.cantidad * it.precioUnitario).toLong() }

    Column(
        modifier = Modifier.animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Materiales", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = if (materiales.isEmpty()) {
                        "Sin materiales"
                    } else {
                        "${materiales.size} materiales · ${formatoCLP(total)}"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onAgregar) { Text("Agregar") }
        }
        ListaMateriales(
            materiales = materiales,
            onEditar = onEditar,
            onQuitar = onQuitar
        )
    }
}

@Composable
private fun SeccionEquipamiento(
    equipamiento: List<EquipamientoObra>,
    onAgregar: () -> Unit,
    onEditar: (EquipamientoObra) -> Unit,
    onQuitar: (EquipamientoObra) -> Unit
) {
    Column(
        modifier = Modifier.animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Equipamiento", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${equipamiento.sumOf { it.cantidad }} unidades",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onAgregar) { Text("Agregar") }
        }
        ListaEquipamiento(
            equipamiento = equipamiento,
            onEditar = onEditar,
            onQuitar = onQuitar
        )
    }
}
