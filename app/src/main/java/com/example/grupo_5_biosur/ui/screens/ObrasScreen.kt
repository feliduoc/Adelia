package com.example.grupo_5_biosur.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.util.fechaLarga

/** Listado de todas las obras, de la más reciente a la más antigua. */
@Composable
fun ObrasScreen(
    obras: List<Obra>,
    onAbrir: (Long) -> Unit,
    onNuevaObra: () -> Unit,
    onGenerarInforme: (Long) -> Unit,
    onVerPosts: () -> Unit,
    onVolverAObra: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ordenadas = obras.sortedWith(
        compareByDescending<Obra> { it.fecha }.thenByDescending { it.horaInicio }
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevaObra) {
                Icon(Icons.Default.Add, contentDescription = "Nueva obra")
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onVolverAObra != null) {
                        IconButton(onClick = onVolverAObra) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver a la obra actual"
                            )
                        }
                    }
                    Text(
                        text = "Obras",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onVerPosts) {
                        Icon(
                            Icons.Default.Public,
                            contentDescription = "Ver publicaciones de la API"
                        )
                    }
                }
            }

            if (ordenadas.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Aún no tienes obras",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Crea la primera con el botón +.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(ordenadas, key = { it.id }) { obra ->
                    TarjetaObra(
                        obra = obra,
                        onClick = { onAbrir(obra.id) },
                        onInforme = { onGenerarInforme(obra.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaObra(
    obra: Obra,
    onClick: () -> Unit,
    onInforme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cantidad = obra.sucesos.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            text = obra.nombre,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp)
        )
        Text(
            text = fechaLarga(obra.fecha),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "${obra.horaInicio} – ${obra.horaFin}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.height(16.dp)
            )
            Text(
                text = obra.ubicacion ?: "Sin ubicación",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$cantidad ${if (cantidad == 1) "suceso" else "sucesos"}",
            style = MaterialTheme.typography.labelSmall
        )
        if (obra.totalPersonal > 0 || obra.totalEquipamiento > 0 || obra.materiales.isNotEmpty()) {
            Text(
                text = "${obra.totalPersonal} personas · ${obra.totalEquipamiento} unidades · " +
                    "${obra.materiales.size} materiales",
                style = MaterialTheme.typography.labelSmall
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onInforme) { Text("Generar informe") }
        }
    }
}
