package com.mastermartini.aplicacionsocial.viewModel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.repository.UsuarioRepository
import com.mastermartini.aplicacionsocial.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PasoRecuperacion { EMAIL, CODIGO, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.EMAIL,
    val email: String = "",
    val codigo: String = "",
    val nuevaPassword: String = "",
    @StringRes val emailError: Int? = null,
    @StringRes val codigoError: Int? = null,
    @StringRes val passwordError: Int? = null,
    val codigoDemo: String? = null,
    val mensajeError: String? = null,
    val cargando: Boolean = false
)

class RecuperarViewModel(
    private val repo: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarUiState())
    val estado: StateFlow<RecuperarUiState> = _estado.asStateFlow()

    fun onEmail(valor: String) = _estado.update {
        it.copy(email = valor, emailError = Validadores.email(valor), mensajeError = null)
    }

    fun onCodigo(valor: String) = _estado.update {
        it.copy(codigo = valor.take(6), codigoError = Validadores.codigo(valor.take(6)), mensajeError = null)
    }

    fun onPassword(valor: String) = _estado.update {
        it.copy(nuevaPassword = valor, passwordError = Validadores.password(valor), mensajeError = null)
    }

    fun enviarCodigo() {
        val s = _estado.value
        val error = Validadores.email(s.email)
        if (error != null) {
            _estado.update { it.copy(emailError = error) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            when (val r = repo.solicitarRecuperacion(s.email)) {
                is Resultado.Exito -> _estado.update {
                    // El backend devuelve el código porque no envía correos (solo demo)
                    it.copy(paso = PasoRecuperacion.CODIGO, codigoDemo = r.datos["codigo"], cargando = false)
                }
                is Resultado.Error -> _estado.update { it.copy(mensajeError = r.mensaje, cargando = false) }
            }
        }
    }

    fun confirmar() {
        val s = _estado.value
        val errorCodigo = Validadores.codigo(s.codigo)
        val errorPassword = Validadores.password(s.nuevaPassword)
        if (errorCodigo != null || errorPassword != null) {
            _estado.update { it.copy(codigoError = errorCodigo, passwordError = errorPassword) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            when (val r = repo.confirmarRecuperacion(s.email, s.codigo, s.nuevaPassword)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(paso = PasoRecuperacion.LISTO, nuevaPassword = "", cargando = false)
                }
                is Resultado.Error -> _estado.update { it.copy(mensajeError = r.mensaje, cargando = false) }
            }
        }
    }
}