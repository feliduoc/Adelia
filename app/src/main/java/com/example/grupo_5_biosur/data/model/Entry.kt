package com.example.grupo_5_biosur.data.model

/** Una foto, una nota de voz o una nota de texto (o una mezcla de ellas). */
data class Entry(
    val id: Long,
    val hora: String,
    val texto: String? = null,
    val rutaFoto: String? = null,
    val rutaAudio: String? = null
)
