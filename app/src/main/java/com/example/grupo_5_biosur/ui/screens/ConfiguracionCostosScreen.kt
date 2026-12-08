package com.example.grupo_5_biosur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.util.textoALong

/** Permite ajustar tarifas y porcentajes usados por el informe. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionCostosScreen(
    configuracion: ConfiguracionCostos,
    onVolver: () -> Unit,
    onGuardar: (ConfiguracionCostos) -> Unit,
    modifier: Modifier = Modifier
) {
    var tarifasPersonal by remember(configuracion) {
        mutableStateOf(
            CategoriaPersonal.entries.associateWith {
                configuracion.tarifaPersonal(it).toString()
            }
        )
    }
    var tarifasEquipamiento by remember(configuracion) {
        mutableStateOf(
            TipoEquipamiento.entries.associateWith {
                configuracion.tarifaEquipamiento(it).toString()
            }
        )
    }
    var herramientaTexto by remember(configuracion) {
        mutableStateOf(configuracion.herramientaMenorPorcentaje.toString())
    }
    var gastosTexto by remember(configuracion) {
        mutableStateOf(configuracion.gastosGeneralesPorcentaje.toString())
    }
    var utilidadTexto by remember(configuracion) {
        mutableStateOf(configuracion.utilidadPorcentaje.toString())
    }
    var ivaTexto by remember(configuracion) {
        mutableStateOf(configuracion.ivaPorcentaje.toString())
    }
    var mermaTexto by remember(configuracion) {
        mutableStateOf(configuracion.mermaMaterialPorcentaje.toString())
    }

    fun restablecer() {
        val base = ConfiguracionCostos()
        tarifasPersonal = CategoriaPersonal.entries.associateWith {
            base.tarifaPersonal(it).toString()
        }
        tarifasEquipamiento = TipoEquipamiento.entries.associateWith {
            base.tarifaEquipamiento(it).toString()
        }
        herramientaTexto = base.herramientaMenorPorcentaje.toString()
        gastosTexto = base.gastosGeneralesPorcentaje.toString()
        utilidadTexto = base.utilidadPorcentaje.toString()
        ivaTexto = base.ivaPorcentaje.toString()
        mermaTexto = base.mermaMaterialPorcentaje.toString()
    }

    fun guardar() {
        val personal = CategoriaPersonal.entries.associateWith { categoria ->
            (textoALong(tarifasPersonal[categoria].orEmpty())
                ?: configuracion.tarifaPersonal(categoria)).coerceIn(0L, 999_999_999L)
        }
        val equipamiento = TipoEquipamiento.entries.associateWith { tipo ->
            (textoALong(tarifasEquipamiento[tipo].orEmpty())
                ?: configuracion.tarifaEquipamiento(tipo)).coerceIn(0L, 999_999_999L)
        }
        onGuardar(
            ConfiguracionCostos(
                tarifasPersonal = personal,
                tarifasEquipamiento = equipamiento,
                herramientaMenorPorcentaje = porcentaje(
                    herramientaTexto,
                    configuracion.herramientaMenorPorcentaje
                ),
                gastosGeneralesPorcentaje = porcentaje(
                    gastosTexto,
                    configuracion.gastosGeneralesPorcentaje
                ),
                utilidadPorcentaje = porcentaje(
                    utilidadTexto,
                    configuracion.utilidadPorcentaje
                ),
                ivaPorcentaje = porcentaje(ivaTexto, configuracion.ivaPorcentaje),
                mermaMaterialPorcentaje = porcentaje(
                    mermaTexto,
                    configuracion.mermaMaterialPorcentaje
                )
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ajustar cálculo") },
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
            Text(
                "Estos valores se usan en todas las obras. Los montos son en pesos chilenos por hora.",
                style = MaterialTheme.typography.bodyMedium
            )

            Text("Mano de obra", style = MaterialTheme.typography.titleMedium)
            CategoriaPersonal.entries.forEach { categoria ->
                CampoNumero(
                    etiqueta = categoria.etiqueta,
                    valor = tarifasPersonal[categoria].orEmpty(),
                    onCambio = { valor ->
                        tarifasPersonal = tarifasPersonal + (categoria to valor)
                    },
                    sufijo = "CLP/h"
                )
            }

            HorizontalDivider()

            Text("Equipamiento", style = MaterialTheme.typography.titleMedium)
            TipoEquipamiento.entries.forEach { tipo ->
                if (tipo == TipoEquipamiento.HERRAMIENTA) {
                    Text(
                        "Herramienta: se calcula como porcentaje de la mano de obra " +
                            "(${configuracion.herramientaMenorPorcentaje}%).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                } else {
                    CampoNumero(
                        etiqueta = tipo.etiqueta,
                        valor = tarifasEquipamiento[tipo].orEmpty(),
                        onCambio = { valor ->
                            tarifasEquipamiento = tarifasEquipamiento + (tipo to valor)
                        },
                        sufijo = "CLP/h"
                    )
                }
            }

            HorizontalDivider()

            Text("Porcentajes", style = MaterialTheme.typography.titleMedium)
            CampoNumero(
                etiqueta = "Herramienta menor",
                valor = herramientaTexto,
                onCambio = { herramientaTexto = it },
                sufijo = "%"
            )
            CampoNumero(
                etiqueta = "Gastos generales",
                valor = gastosTexto,
                onCambio = { gastosTexto = it },
                sufijo = "%"
            )
            CampoNumero(
                etiqueta = "Utilidad",
                valor = utilidadTexto,
                onCambio = { utilidadTexto = it },
                sufijo = "%"
            )
            CampoNumero(
                etiqueta = "IVA",
                valor = ivaTexto,
                onCambio = { ivaTexto = it },
                sufijo = "%"
            )
            CampoNumero(
                etiqueta = "Merma de materiales",
                valor = mermaTexto,
                onCambio = { mermaTexto = it },
                sufijo = "%"
            )

            Text(
                "Referencias: gastos generales 8–22%, utilidad 5–15%, IVA 19%. " +
                    "Los valores por defecto son solo un punto de partida.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Button(
                onClick = { guardar() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar configuración") }

            OutlinedButton(
                onClick = { restablecer() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Restablecer valores de referencia") }
        }
    }
}

/** Campo numérico con una etiqueta a la izquierda y una unidad a la derecha. */
@Composable
private fun CampoNumero(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    sufijo: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            suffix = { Text(sufijo) },
            modifier = Modifier.width(150.dp)
        )
    }
}

/** Convierte un texto en un porcentaje entre 0 y 100. */
private fun porcentaje(texto: String, valorAnterior: Int): Int =
    (texto.trim().toIntOrNull() ?: valorAnterior).coerceIn(0, 100)
