package com.example.grupo_5_biosur.ui.state

import com.example.grupo_5_biosur.data.model.Post

/** Estado de la pantalla de publicaciones. */
data class PostsUiState(
    val cargando: Boolean = false,
    val posts: List<Post> = emptyList(),
    val error: String? = null
)
