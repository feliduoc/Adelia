package com.example.grupo_5_biosur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grupo_5_biosur.data.repository.PostRepository
import com.example.grupo_5_biosur.data.repository.PostRepositoryImpl
import com.example.grupo_5_biosur.ui.state.PostsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel independiente para la pantalla de publicaciones. */
class PostsViewModel(
    private val repositorio: PostRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(PostsUiState())
    val estado: StateFlow<PostsUiState> = _estado.asStateFlow()

    init {
        cargarPosts()
    }

    /** Solicita las publicaciones y actualiza el estado de la pantalla. */
    fun cargarPosts() {
        if (_estado.value.cargando) return
        _estado.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            val resultado = repositorio.obtenerPosts()
            _estado.update { actual ->
                resultado.fold(
                    onSuccess = { posts ->
                        actual.copy(cargando = false, posts = posts, error = null)
                    },
                    onFailure = { error ->
                        actual.copy(
                            cargando = false,
                            error = error.message
                                ?: "No se pudieron cargar las publicaciones."
                        )
                    }
                )
            }
        }
    }

    companion object {
        /** Fábrica que inyecta la implementación real del repositorio. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PostsViewModel(PostRepositoryImpl()) }
        }
    }
}
