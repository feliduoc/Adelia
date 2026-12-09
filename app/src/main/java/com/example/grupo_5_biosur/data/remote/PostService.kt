package com.example.grupo_5_biosur.data.remote

import com.example.grupo_5_biosur.data.model.Post
import retrofit2.http.GET
import retrofit2.http.Path

/** Contrato de la API REST de publicaciones. */
interface PostService {

    /** Obtiene todas las publicaciones. */
    @GET("posts")
    suspend fun obtenerPosts(): List<Post>

    /** Obtiene una publicación por su identificador. */
    @GET("posts/{id}")
    suspend fun obtenerPost(@Path("id") id: Int): Post
}
