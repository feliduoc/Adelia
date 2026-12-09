package com.example.grupo_5_biosur.ui.state

import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.Obra

/**
 * Todo lo que la UI necesita para dibujarse.
 * El ViewModel es el único que modifica este estado.
 */
data class AdeliaUiState(
    val obras: List<Obra> = emptyList(),
    val obraAbiertaId: Long? = null,
    val pantalla: Pantalla = Pantalla.OBRAS,
    val camaraAbierta: Boolean = false,
    val grabando: Boolean = false,
    val segundosGrabando: Int = 0,
    val obteniendoUbicacion: Boolean = false,
    val sucesoElegido: Long? = null,
    val destino: Long? = null,
    val mostrarDialogoRenombrar: Boolean = false,
    val nombreEditado: String = "",
    val mostrarDialogoNota: Boolean = false,
    val textoNota: String = "",
    val nuevaObra: NuevaObraUiState = NuevaObraUiState(),
    val configuracionCostos: ConfiguracionCostos = ConfiguracionCostos(),
    val mensaje: String? = null
) {
    /** Obra que se está mostrando, si hay una seleccionada. */
    val obraAbierta: Obra?
        get() = obras.firstOrNull { it.id == obraAbiertaId }
}
