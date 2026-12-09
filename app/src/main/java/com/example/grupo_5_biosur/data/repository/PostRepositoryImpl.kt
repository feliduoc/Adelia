package com.example.grupo_5_biosur.data.repository

import com.example.grupo_5_biosur.data.model.Post
import com.example.grupo_5_biosur.data.remote.PostService
import com.example.grupo_5_biosur.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Implementación de [PostRepository] sobre Retrofit. */
class PostRepositoryImpl(
    private val servicio: PostService = RetrofitClient.postService
) : PostRepository {

    override suspend fun obtenerPosts(): Result<List<Post>> = conRed {
        servicio.obtenerPosts()
    }

    override suspend fun obtenerPost(id: Int): Result<Post> = conRed {
        servicio.obtenerPost(id)
    }

    /** Ejecuta la llamada en segundo plano y envuelve el resultado o el error. */
    private suspend fun <T> conRed(bloque: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(bloque())
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                Result.failure(error)
            }
        }
}
