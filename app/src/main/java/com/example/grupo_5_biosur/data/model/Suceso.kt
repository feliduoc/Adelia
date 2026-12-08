package com.example.grupo_5_biosur.data.model

/** Un suceso de la obra: una entrada principal con sus adjuntos conectados. */
data class Suceso(
    val id: Long,
    val principal: Entry,
    val adjuntos: List<Entry> = emptyList()
)
