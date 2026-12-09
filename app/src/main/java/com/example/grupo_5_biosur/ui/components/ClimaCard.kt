package com.example.grupo_5_biosur.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.grupo_5_biosur.ui.state.ClimaUiState
import com.example.grupo_5_biosur.util.descripcionClima
import com.example.grupo_5_biosur.util.iconoClima
import java.util.Locale

/** Tarjeta con el clima actual en la ubicación de la obra. */
@Composable
fun ClimaCard(
    estado: ClimaUiState,
    onActualizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Clima en la obra",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onActualizar, enabled = !estado.cargando) {
                Icon(Icons.Default.Refresh, contentDescription = "Actualizar clima")
            }
        }

        when {
            estado.cargando && estado.clima == null -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Consultando el clima…",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            estado.error != null && estado.clima == null -> {
                Text(
                    text = estado.error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            estado.clima != null -> {
                val clima = requireNotNull(estado.clima)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = iconoClima(clima.codigo),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                "%.1f °C",
                                clima.temperatura
                            ),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = descripcionClima(clima.codigo),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = String.format(
                        Locale.getDefault(),
                        "Humedad %d%% · Viento %.1f km/h",
                        clima.humedad,
                        clima.viento
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                )
                if (estado.error != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "No se pudo actualizar: ${estado.error}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
