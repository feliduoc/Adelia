package com.example.grupo_5_biosur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grupo_5_biosur.data.repository.ClimaRepository
import com.example.grupo_5_biosur.data.repository.ClimaRepositoryImpl
import com.example.grupo_5_biosur.ui.state.ClimaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel independiente para la tarjeta de clima. */
class ClimaViewModel(
    private val repositorio: ClimaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(ClimaUiState())
    val estado: StateFlow<ClimaUiState> = _estado.asStateFlow()

    private var ultimaConsulta: Pair<Double, Double>? = null

    /** Carga el clima actual, evitando repetir la misma consulta. */
    fun cargar(latitud: Double, longitud: Double, forzar: Boolean = false) {
        val consulta = latitud to longitud
        if (!forzar &&
            consulta == ultimaConsulta &&
            (_estado.value.clima != null || _estado.value.cargando)
        ) {
            return
        }

        ultimaConsulta = consulta
        _estado.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            val resultado = repositorio.obtenerClima(latitud, longitud)
            _estado.update { actual ->
                resultado.fold(
                    onSuccess = { clima ->
                        actual.copy(cargando = false, clima = clima, error = null)
                    },
                    onFailure = { error ->
                        actual.copy(
                            cargando = false,
                            error = error.message ?: "No se pudo obtener el clima"
                        )
                    }
                )
            }
        }
    }

    companion object {
        /** Fábrica que inyecta la implementación real del repositorio. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ClimaViewModel(ClimaRepositoryImpl()) }
        }
    }
}
