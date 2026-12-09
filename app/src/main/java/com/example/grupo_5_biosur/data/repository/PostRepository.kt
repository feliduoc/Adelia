package com.example.grupo_5_biosur.data.repository

import com.example.grupo_5_biosur.data.model.Post

/** Fuente de datos de las publicaciones remotas. */
interface PostRepository {

    /** Carga todas las publicaciones disponibles. */
    suspend fun obtenerPosts(): Result<List<Post>>

    /** Carga una publicación por su identificador. */
    suspend fun obtenerPost(id: Int): Result<Post>
}
