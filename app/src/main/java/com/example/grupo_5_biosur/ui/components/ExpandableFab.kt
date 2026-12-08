package com.example.grupo_5_biosur.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.grupo_5_biosur.ui.theme.Grupo_5_biosurTheme
import kotlin.math.sqrt

/** Tiempo mínimo, en milisegundos, para considerar una pulsación como larga. */
private const val MS_PULSACION_LARGA = 350L

/** Distancia mínima de arrastre para elegir una opción. */
private val UMBRAL_ARRASTRE = 26.dp

/** Las tres formas de crear una entrada y la dirección que las activa. */
private enum class OpcionNota(
    val descripcion: String,
    val icono: ImageVector,
    val direccionX: Float,
    val direccionY: Float
) {
    VOZ("Nota de voz", Icons.Default.Mic, -0.805f, -0.593f),
    CAMARA("Cámara", Icons.Default.CameraAlt, 0f, -1f),
    TEXTO("Nota de texto", Icons.Default.Keyboard, 0.805f, -0.593f)
}

/**
 * Botón flotante con dos formas de uso:
 * - Un toque abre o cierra las opciones.
 * - Mantener presionado abre el menú y permite arrastrar hacia una opción
 *   (izquierda: voz, arriba: cámara, derecha: texto) para elegirla sin soltar.
 */
@Composable
fun ExpandableFab(
    onMicrofono: () -> Unit,
    onCamara: () -> Unit,
    onTeclado: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    var arrastrando by remember { mutableStateOf(false) }
    var resaltada by remember { mutableStateOf<OpcionNota?>(null) }
    var ignorarClick by remember { mutableStateOf(false) }

    // Los callbacks se mantienen actualizados sin reiniciar el gesto.
    val microfonoActual by rememberUpdatedState(onMicrofono)
    val camaraActual by rememberUpdatedState(onCamara)
    val tecladoActual by rememberUpdatedState(onTeclado)
    val haptico = LocalHapticFeedback.current

    fun ejecutar(opcion: OpcionNota) {
        expandido = false
        arrastrando = false
        resaltada = null
        when (opcion) {
            OpcionNota.VOZ -> microfonoActual()
            OpcionNota.CAMARA -> camaraActual()
            OpcionNota.TEXTO -> tecladoActual()
        }
    }

    val gesto = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            val abajo = awaitFirstDown(requireUnconsumed = false)
            val inicio = abajo.position
            val inicioMs = System.currentTimeMillis()
            val umbral = UMBRAL_ARRASTRE.toPx()
            var pulsacionLarga = false
            var seleccion: OpcionNota? = null
            var terminar = false

            fun activarPulsacionLarga() {
                if (pulsacionLarga) return
                pulsacionLarga = true
                arrastrando = true
                expandido = true
                resaltada = null
                ignorarClick = true
                haptico.performHapticFeedback(HapticFeedbackType.LongPress)
            }

            try {
                while (!terminar) {
                    // Antes de la pulsación larga esperamos con un límite de tiempo.
                    // Si no llega ningún evento, el dedo sigue apoyado: se abre el menú.
                    val evento = if (pulsacionLarga) {
                        awaitPointerEvent()
                    } else {
                        withTimeoutOrNull(MS_PULSACION_LARGA) { awaitPointerEvent() }
                    }

                    if (evento == null) {
                        activarPulsacionLarga()
                        continue
                    }

                    val cambio = evento.changes.firstOrNull { it.id == abajo.id } ?: break
                    val dx = cambio.position.x - inicio.x
                    val dy = cambio.position.y - inicio.y
                    val distancia = sqrt(dx * dx + dy * dy)

                    // Algunos dispositivos envían eventos aunque el dedo no se mueva.
                    // En ese caso la pulsación larga se detecta por tiempo transcurrido.
                    if (!pulsacionLarga && cambio.pressed &&
                        System.currentTimeMillis() - inicioMs >= MS_PULSACION_LARGA
                    ) {
                        activarPulsacionLarga()
                    }

                    if (pulsacionLarga) {
                        val nueva = opcionEnDireccion(dx, dy, umbral)
                        if (nueva != null && nueva != resaltada) {
                            haptico.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        seleccion = nueva
                        resaltada = nueva
                    } else if (distancia > viewConfiguration.touchSlop) {
                        // Se movió antes de tiempo: no es una pulsación larga.
                        terminar = true
                    }

                    if (!cambio.pressed) {
                        terminar = true
                        if (pulsacionLarga) {
                            // Se consume el levantamiento para que el toque no
                            // vuelva a abrir/cerrar el menú.
                            cambio.consume()
                            seleccion?.let { ejecutar(it) }
                            arrastrando = false
                            resaltada = null
                            ignorarClick = false
                        }
                        // Si fue un toque corto, el onClick del botón lo resuelve.
                    } else if (pulsacionLarga) {
                        cambio.consume()
                    }
                }
            } finally {
                arrastrando = false
                resaltada = null
                ignorarClick = false
            }
        }
    }

    // El contenedor es más grande que el botón para que las opciones
    // queden dentro de sus límites y reciban los toques.
    Box(modifier = modifier.size(width = 250.dp, height = 220.dp)) {
        OpcionFab(
            opcion = OpcionNota.VOZ,
            visible = expandido,
            resaltada = resaltada == OpcionNota.VOZ,
            desplazamientoX = (-84).dp,
            desplazamientoY = (-64).dp,
            indice = 0,
            onClick = { ejecutar(OpcionNota.VOZ) }
        )
        OpcionFab(
            opcion = OpcionNota.CAMARA,
            visible = expandido,
            resaltada = resaltada == OpcionNota.CAMARA,
            desplazamientoX = 0.dp,
            desplazamientoY = (-104).dp,
            indice = 1,
            onClick = { ejecutar(OpcionNota.CAMARA) }
        )
        OpcionFab(
            opcion = OpcionNota.TEXTO,
            visible = expandido,
            resaltada = resaltada == OpcionNota.TEXTO,
            desplazamientoX = 84.dp,
            desplazamientoY = (-64).dp,
            indice = 2,
            onClick = { ejecutar(OpcionNota.TEXTO) }
        )

        val escalaFab by animateFloatAsState(
            targetValue = if (arrastrando) 1.08f else 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
            label = "escalaFab"
        )

        FloatingActionButton(
            onClick = {
                if (ignorarClick) {
                    // El toque forma parte de una pulsación larga ya atendida.
                    ignorarClick = false
                } else {
                    expandido = !expandido
                }
            },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(72.dp)
                .graphicsLayer {
                    scaleX = escalaFab
                    scaleY = escalaFab
                }
                .then(gesto)
        ) {
            AnimatedContent(
                targetState = expandido,
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.6f)) togetherWith
                        (fadeOut(tween(100)) + scaleOut(targetScale = 0.6f))
                },
                label = "iconoFab"
            ) { abierto ->
                Icon(
                    imageVector = if (abierto) Icons.Default.Close else Icons.Default.Edit,
                    contentDescription = if (abierto) "Cerrar opciones" else "Agregar entrada"
                )
            }
        }
    }
}

/** Elige la opción cuya dirección se parece más al arrastre del dedo. */
private fun opcionEnDireccion(dx: Float, dy: Float, umbral: Float): OpcionNota? {
    val distancia = sqrt(dx * dx + dy * dy)
    if (distancia < umbral) return null
    val nx = dx / distancia
    val ny = dy / distancia
    val mejor = OpcionNota.entries
        .maxByOrNull { it.direccionX * nx + it.direccionY * ny }
        ?: return null
    val afinidad = mejor.direccionX * nx + mejor.direccionY * ny
    return mejor.takeIf { afinidad > 0.25f }
}

@Composable
private fun BoxScope.OpcionFab(
    opcion: OpcionNota,
    visible: Boolean,
    resaltada: Boolean,
    desplazamientoX: Dp,
    desplazamientoY: Dp,
    indice: Int,
    onClick: () -> Unit
) {
    val densidad = LocalDensity.current
    val inicioX = with(densidad) { (-desplazamientoX).roundToPx() }
    val inicioY = with(densidad) { (-desplazamientoY).roundToPx() }
    val retraso = indice * 45

    val escalaResalte by animateFloatAsState(
        targetValue = if (resaltada) 1.24f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium),
        label = "escalaOpcion"
    )
    val colorFondo by animateColorAsState(
        targetValue = if (resaltada) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(140),
        label = "colorOpcion"
    )

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .offset(x = desplazamientoX, y = desplazamientoY),
        enter = fadeIn(tween(durationMillis = 140, delayMillis = retraso)) +
            scaleIn(
                initialScale = 0.35f,
                animationSpec = spring(
                    dampingRatio = 0.55f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) +
            slideIn(
                initialOffset = { IntOffset(inicioX, inicioY) },
                animationSpec = tween(durationMillis = 260, delayMillis = retraso)
            ),
        exit = fadeOut(tween(durationMillis = 90)) +
            scaleOut(targetScale = 0.35f, animationSpec = tween(130)) +
            slideOut(
                targetOffset = { IntOffset(inicioX, inicioY) },
                animationSpec = tween(150)
            ),
        label = "opcion${opcion.name}"
    ) {
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = colorFondo,
            contentColor = Color.White,
            modifier = Modifier
                .size(52.dp)
                .graphicsLayer {
                    scaleX = escalaResalte
                    scaleY = escalaResalte
                }
        ) {
            Icon(opcion.icono, contentDescription = opcion.descripcion)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpandableFabPreview() {
    Grupo_5_biosurTheme {
        ExpandableFab(onMicrofono = {}, onCamara = {}, onTeclado = {})
    }
}
