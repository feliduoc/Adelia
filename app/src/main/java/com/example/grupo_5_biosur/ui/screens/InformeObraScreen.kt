package com.example.grupo_5_biosur.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.util.CalculadoraInforme
import com.example.grupo_5_biosur.util.fechaLarga
import com.example.grupo_5_biosur.util.formatoCLP
import com.example.grupo_5_biosur.util.formatoNumero

/** Muestra el valor estimado de la obra con el desglose de recursos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InformeObraScreen(
    obra: Obra,
    configuracion: ConfiguracionCostos,
    onVolver: () -> Unit,
    onAjustarCalculo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val informe = remember(obra, configuracion) {
        CalculadoraInforme.calcular(obra, configuracion)
    }
    var animarTotal by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animarTotal = true }
    val progresoTotal by animateFloatAsState(
        targetValue = if (animarTotal) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "totalInforme"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Informe de obra") },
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(obra.nombre, style = MaterialTheme.typography.titleLarge)
                Text(fechaLarga(obra.fecha), style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${obra.horaInicio} – ${obra.horaFin} · " +
                        "${formatoNumero(informe.duracionHoras)} h",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    obra.ubicacion ?: "Sin ubicación",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (informe.duracionHoras <= 0.0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "La duración es 0 h. Revisa las horas de inicio y fin para obtener un valor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            SeccionInforme(
                titulo = "Mano de obra",
                subtotal = informe.subtotalPersonal
            ) {
                if (informe.personal.isEmpty()) {
                    TextoVacio("Sin personal registrado.")
                }
                informe.personal.forEach { linea ->
                    FilaInforme(
                        titulo = "${linea.equipo} · ${linea.categoria.etiqueta}",
                        detalle = "${linea.cantidad} × ${formatoNumero(linea.horas)} h × " +
                            formatoCLP(linea.tarifaHora),
                        monto = formatoCLP(linea.subtotal)
                    )
                }
            }

            FilaSuelta(
                titulo = "Herramienta menor (${configuracion.herramientaMenorPorcentaje}%)",
                detalle = "Calculada sobre la mano de obra",
                monto = formatoCLP(informe.herramientaMenor)
            )

            SeccionInforme(
                titulo = "Equipamiento",
                subtotal = informe.subtotalEquipamiento
            ) {
                if (informe.equipamiento.isEmpty()) {
                    TextoVacio("Sin equipamiento registrado.")
                }
                informe.equipamiento.forEach { linea ->
                    val esHerramienta = linea.tipo == TipoEquipamiento.HERRAMIENTA
                    FilaInforme(
                        titulo = "${linea.nombre} · ${linea.tipo.etiqueta}",
                        detalle = if (esHerramienta) {
                            "Incluida en el porcentaje de herramienta menor"
                        } else {
                            "${linea.cantidad} × ${formatoNumero(linea.horas)} h × " +
                                formatoCLP(linea.tarifaHora)
                        },
                        monto = if (esHerramienta) "—" else formatoCLP(linea.subtotal)
                    )
                }
            }

            SeccionInforme(
                titulo = "Materiales",
                subtotal = informe.subtotalMateriales
            ) {
                if (informe.materiales.isEmpty()) {
                    TextoVacio("Sin materiales registrados.")
                }
                informe.materiales.forEach { linea ->
                    FilaInforme(
                        titulo = linea.nombre,
                        detalle = "${formatoNumero(linea.cantidad)} ${linea.unidad.etiqueta} × " +
                            "${formatoCLP(linea.precioUnitario)} + " +
                            "${configuracion.mermaMaterialPorcentaje}% merma",
                        monto = formatoCLP(linea.subtotal)
                    )
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ResumenFila("Costo directo", formatoCLP(informe.costoDirecto), fuerte = true)
                ResumenFila(
                    "Gastos generales (${configuracion.gastosGeneralesPorcentaje}%)",
                    formatoCLP(informe.gastosGenerales)
                )
                ResumenFila(
                    "Utilidad (${configuracion.utilidadPorcentaje}%)",
                    formatoCLP(informe.utilidad)
                )
                ResumenFila("Subtotal neto", formatoCLP(informe.subtotalNeto), fuerte = true)
                ResumenFila(
                    "IVA (${configuracion.ivaPorcentaje}%)",
                    formatoCLP(informe.iva)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Text(
                    "TOTAL ESTIMADO",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    formatoCLP((informe.total.toDouble() * progresoTotal).toLong()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(
                "Estimación referencial calculada con las tarifas y porcentajes configurados. " +
                    "Ajusta los valores según tu empresa, región y tipo de obra.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            OutlinedButton(
                onClick = onAjustarCalculo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ajustar cálculo")
            }
        }
    }
}

@Composable
private fun SeccionInforme(
    titulo: String,
    subtotal: Long,
    contenido: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Text(formatoCLP(subtotal), style = MaterialTheme.typography.titleSmall)
        }
        contenido()
    }
}

@Composable
private fun FilaInforme(titulo: String, detalle: String, monto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Text(
                detalle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        Text(monto, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun FilaSuelta(titulo: String, detalle: String, monto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Text(
                detalle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        Text(monto, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ResumenFila(etiqueta: String, monto: String, fuerte: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            etiqueta,
            style = if (fuerte) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodyMedium
            },
            modifier = Modifier.weight(1f)
        )
        Text(
            monto,
            style = if (fuerte) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodyMedium
            }
        )
    }
}

@Composable
private fun TextoVacio(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    )
}
