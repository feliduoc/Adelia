package com.example.grupo_5_biosur.data.model

import com.google.gson.annotations.SerializedName

/** Publicación obtenida desde la API REST de ejemplo. */
data class Post(
    @SerializedName("userId") val usuarioId: Int = 0,
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val titulo: String = "",
    @SerializedName("body") val contenido: String = ""
)
