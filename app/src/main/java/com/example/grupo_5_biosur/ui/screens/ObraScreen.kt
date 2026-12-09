package com.example.grupo_5_biosur.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.Suceso
import com.example.grupo_5_biosur.ui.components.BarraGrabacion
import com.example.grupo_5_biosur.ui.components.ClimaCard
import com.example.grupo_5_biosur.ui.components.ExpandableFab
import com.example.grupo_5_biosur.ui.components.SucesoCard
import com.example.grupo_5_biosur.ui.viewmodel.ClimaViewModel

/** Notas y sucesos de una obra concreta. */
@Composable
fun ObraScreen(
    nombre: String,
    fecha: String,
    horaInicio: String,
    horaFin: String,
    ubicacion: String?,
    latitud: Double?,
    longitud: Double?,
    personal: List<PersonalObra>,
    equipamiento: List<EquipamientoObra>,
    materiales: List<MaterialObra>,
    sucesos: List<Suceso>,
    onRecursos: () -> Unit,
    onInforme: () -> Unit,
    onSucesoClick: (Long) -> Unit,
    onRenombrar: () -> Unit,
    onVerObras: () -> Unit,
    grabando: Boolean,
    segundosGrabando: Int,
    onMicrofono: () -> Unit,
    onCamara: () -> Unit,
    onTeclado: () -> Unit,
    onDetenerGrabacion: () -> Unit,
    onCancelarGrabacion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estadoLista = rememberLazyListState()

    // Cada vez que se crea un suceso nuevo, baja hasta él
    LaunchedEffect(sucesos.size) {
        if (sucesos.isNotEmpty()) estadoLista.animateScrollToItem(sucesos.size)
    }

    // Clima actual en las coordenadas GPS de la obra
    val climaViewModel: ClimaViewModel = viewModel(factory = ClimaViewModel.Factory)
    val climaEstado by climaViewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(latitud, longitud) {
        if (latitud != null && longitud != null) {
            climaViewModel.cargar(latitud, longitud)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            AnimatedContent(
                targetState = grabando,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.8f)) togetherWith
                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
                },
                label = "fabGrabacion"
            ) { estaGrabando ->
                if (estaGrabando) {
                    BarraGrabacion(
                        segundos = segundosGrabando,
                        onDetener = onDetenerGrabacion,
                        onCancelar = onCancelarGrabacion
                    )
                } else {
                    ExpandableFab(
                        onMicrofono = onMicrofono,
                        onCamara = onCamara,
                        onTeclado = onTeclado
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        LazyColumn(
            state = estadoLista,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVerObras) {
                        Icon(Icons.Default.Menu, contentDescription = "Ver todas las obras")
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onRenombrar)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = nombre,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Cambiar nombre de la obra",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(18.dp)
                            )
                        }
                        Text(fecha, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "$horaInicio – $horaFin · ${ubicacion ?: "Sin ubicación"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (latitud != null && longitud != null) {
                item {
                    ClimaCard(
                        estado = climaEstado,
                        onActualizar = {
                            climaViewModel.cargar(latitud, longitud, forzar = true)
                        }
                    )
                }
            }
            item {
                ResumenRecursos(
                    personal = personal,
                    equipamiento = equipamiento,
                    materiales = materiales,
                    onClick = onRecursos
                )
            }
            item {
                Button(
                    onClick = onInforme,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generar informe")
                }
            }
            if (sucesos.isEmpty()) {
                item {
                    Text(
                        "Aún no hay sucesos. Toca el botón de abajo para crear el primero con una foto, una nota de voz o una nota de texto.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            itemsIndexed(sucesos, key = { _, suceso -> suceso.id }) { index, suceso ->
                SucesoCard(
                    suceso = suceso,
                    derecha = index % 2 == 1,
                    onClick = { onSucesoClick(suceso.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

/** Resumen de la dotación y el equipamiento, con acceso a su administración. */
@Composable
private fun ResumenRecursos(
    personal: List<PersonalObra>,
    equipamiento: List<EquipamientoObra>,
    materiales: List<MaterialObra>,
    onClick: () -> Unit
) {
    val totalPersonas = personal.sumOf { it.cantidad }
    val totalEquipos = equipamiento.sumOf { it.cantidad }
    val totalMateriales = materiales.size

    val resumenEquipos = personal
        .groupBy { it.equipo ?: "Sin equipo" }
        .entries
        .sortedWith(compareBy({ it.key == "Sin equipo" }, { it.key }))
        .joinToString(" · ") { (equipo, filas) ->
            "$equipo ${filas.sumOf { it.cantidad }}"
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .animateContentSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Equipos y personal", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$totalPersonas personas · $totalEquipos unidades · " +
                        "$totalMateriales materiales",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Administrar equipos y personal",
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        if (resumenEquipos.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = resumenEquipos,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }
    }
}
