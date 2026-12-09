package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.data.model.Post
import com.example.grupo_5_biosur.data.remote.PostService
import com.example.grupo_5_biosur.data.repository.PostRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostRepositoryTest {

    @Test
    fun `devuelve las publicaciones del servicio`() = runBlocking {
        val repositorio = PostRepositoryImpl(
            servicio = object : PostService {
                override suspend fun obtenerPosts(): List<Post> = listOf(
                    Post(usuarioId = 1, id = 1, titulo = "Hola", contenido = "Mundo")
                )

                override suspend fun obtenerPost(id: Int): Post = Post(id = id)
            }
        )

        val resultado = repositorio.obtenerPosts()

        assertTrue(resultado.isSuccess)
        assertEquals(1, resultado.getOrThrow().size)
        assertEquals("Hola", resultado.getOrThrow().first().titulo)
    }

    @Test
    fun `devuelve failure cuando el servicio falla`() = runBlocking {
        val repositorio = PostRepositoryImpl(
            servicio = object : PostService {
                override suspend fun obtenerPosts(): List<Post> = error("Sin conexión")

                override suspend fun obtenerPost(id: Int): Post = error("Sin conexión")
            }
        )

        val resultado = repositorio.obtenerPosts()

        assertTrue(resultado.isFailure)
    }

    @Test
    fun `devuelve una publicacion por id`() = runBlocking {
        val repositorio = PostRepositoryImpl(
            servicio = object : PostService {
                override suspend fun obtenerPosts(): List<Post> = emptyList()

                override suspend fun obtenerPost(id: Int): Post =
                    Post(usuarioId = 2, id = id, titulo = "Detalle", contenido = "Cuerpo")
            }
        )

        val resultado = repositorio.obtenerPost(7)

        assertTrue(resultado.isSuccess)
        assertEquals(7, resultado.getOrThrow().id)
        assertEquals("Detalle", resultado.getOrThrow().titulo)
    }

    @Test
    fun `devuelve failure al pedir una publicacion inexistente`() = runBlocking {
        val repositorio = PostRepositoryImpl(
            servicio = object : PostService {
                override suspend fun obtenerPosts(): List<Post> = emptyList()

                override suspend fun obtenerPost(id: Int): Post = error("No encontrada")
            }
        )

        val resultado = repositorio.obtenerPost(999)

        assertTrue(resultado.isFailure)
    }
}
