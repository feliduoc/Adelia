package com.example.grupo_5_biosur.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** Reemplaza al botón flotante mientras se graba una nota de voz. */
@Composable
fun BarraGrabacion(
    segundos: Int,
    onDetener: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(40.dp))
            .background(Color.White)
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onCancelar) {
            Icon(Icons.Default.Close, contentDescription = "Cancelar grabación")
        }
        val pulso = rememberInfiniteTransition(label = "pulsoGrabacion")
        val escalaPunto by pulso.animateFloat(
            initialValue = 0.75f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "escalaPuntoGrabacion"
        )
        Box(
            modifier = Modifier
                .size(12.dp)
                .graphicsLayer {
                    scaleX = escalaPunto
                    scaleY = escalaPunto
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiary)
        )
        AnimatedContent(
            targetState = "%02d:%02d".format(segundos / 60, segundos % 60),
            transitionSpec = {
                fadeIn(tween(140)) togetherWith fadeOut(tween(100))
            },
            label = "tiempoGrabacion"
        ) { tiempo ->
            Text(text = tiempo, style = MaterialTheme.typography.bodyMedium)
        }
        FloatingActionButton(
            onClick = onDetener,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = Color.White,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(Icons.Default.Stop, contentDescription = "Detener y guardar")
        }
    }
}
