package com.mastermartini.aplicacionsocial.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.repository.CursoRepository
import com.mastermartini.aplicacionsocial.model.Receta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RecetaUiState {
    data object Cargando : RecetaUiState
    data class Exito(val receta: Receta) : RecetaUiState
    data object SinReceta : RecetaUiState
    data class Error(val mensaje: String) : RecetaUiState
}

class RecetaViewModel(
    private val repo: CursoRepository = CursoRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<RecetaUiState>(RecetaUiState.Cargando)
    val estado: StateFlow<RecetaUiState> = _estado.asStateFlow()

    fun cargar(cursoId: Int) {
        viewModelScope.launch {
            _estado.value = RecetaUiState.Cargando
            _estado.value = when (val r = repo.receta(cursoId)) {
                is Resultado.Exito -> RecetaUiState.Exito(r.datos)
                // El backend responde 404 con "Sin receta" cuando el curso no tiene una
                is Resultado.Error ->
                    if (r.mensaje == "Sin receta") RecetaUiState.SinReceta
                    else RecetaUiState.Error(r.mensaje)
            }
        }
    }
}