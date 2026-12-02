package ccom.mastermartini.aplicacionsocial.viewModel

import android.app.Application
import android.graphics.Bitmap
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.aplicacionsocial.data.UserPreferences
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.model.FakeDatabase
import com.mastermartini.aplicacionsocial.model.Rol
import com.mastermartini.aplicacionsocial.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)

    // Email de la sesión guardada con "Recordarme", o null si no hay.
    // Vulneracion a arreglar: Cuando uno crea una cuenta lo dirige con email
    // y contrasenia directamente al login, deberia NO carrear la contrasenia

    val sesionGuardada: Flow<String?> = userPreferences.userEmailFlow

    // ESTADO DEL TEMA
    var isDarkMode by mutableStateOf(false)
        private set

    fun toggleTheme() {
        isDarkMode = !isDarkMode
    }

    // Formulario
    var nombre by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var emailError by mutableStateOf<String?>(null)
        private set
    var passwordError by mutableStateOf<String?>(null)
        private set
    var mensajeGlobal by mutableStateOf("")
        private set
    var recordarme by mutableStateOf(false)
        private set

    // Sesion y perfil
    var usuarioLogueado by mutableStateOf("Usuario")
        private set
    var esAdmin by mutableStateOf(false)
        private set
    var fotoPerfil by mutableStateOf<Bitmap?>(null)
        private set
    var acabaDeCerrarSesion by mutableStateOf(false)
        private set

    private val _historialVideos = mutableStateListOf<String>()
    val historialVideos: List<String> = _historialVideos

    // --- Cursos ---
    private val _cursos = FakeDatabase.cursosPosibles.toMutableStateList()

    // Cursos visibles para todos: solo los aprobados
    val cursosPublicados: List<Curso>
        get() = _cursos.filter { it.estado == EstadoCurso.APROBADO }

    // Cursos que esperan revisión del administrador
    val cursosPendientes: List<Curso>
        get() = _cursos.filter { it.estado == EstadoCurso.PENDIENTE }

    // Videos subidos por el usuario actual, con su estado de revisión
    val misVideos: List<Curso>
        get() = if (email.isEmpty()) emptyList() else _cursos.filter { it.autor == email }

    fun cursoPorId(id: Int): Curso? = _cursos.firstOrNull { it.id == id }

    fun onNombreChange(value: String) {
        nombre = value
    }

    fun onEmailChange(value: String) {
        email = value
        emailError = if (Patterns.EMAIL_ADDRESS.matcher(value).matches()) null else "Formato inválido"
    }

    fun onPasswordChange(value: String) {
        password = value
        passwordError = if (value.length >= 6) null else "Mínimo 6 caracteres"
    }

    fun onRecordarmeChange(value: Boolean) {
        recordarme = value
    }

    fun onFotoCambiada(foto: Bitmap) {
        fotoPerfil = foto
    }

    fun login(): Boolean {
        val usuario = FakeDatabase.login(email, password)
        if (usuario == null) {
            mensajeGlobal = "Credenciales inválidas"
            return false
        }

        mensajeGlobal = "Inicio de sesión exitoso"
        usuarioLogueado = nombreDesde(email)
        esAdmin = usuario.rol == Rol.ADMIN
        acabaDeCerrarSesion = false

        if (recordarme) {
            val emailAGuardar = email
            viewModelScope.launch { userPreferences.saveUserEmail(emailAGuardar) }
        }
        return true
    }

    // Restaura la sesión guardada (auto-login).
    fun restaurarSesion(emailGuardado: String) {
        email = emailGuardado
        usuarioLogueado = nombreDesde(emailGuardado)
        esAdmin = FakeDatabase.buscarPorEmail(emailGuardado)?.rol == Rol.ADMIN
    }

    fun registrar(): Boolean {
        if (emailError != null || passwordError != null || nombre.isBlank()) return false

        val registrado = FakeDatabase.registrar(Usuario(nombre, email, password))
        if (registrado) {
            mensajeGlobal = "Registro exitoso. Inicia sesión."
            // Arreglo de la vulneración señalada: limpia la contraseña para no carrearla al Login
            password = ""
        } else {
            mensajeGlobal = "El usuario ya existe"
        }
        return registrado
    }

    // Te registra el video que acabas de ver
    fun agregarVideoVisto(titulo: String) {
        if (titulo !in _historialVideos) _historialVideos.add(titulo)
    }

    // Agrega un video nuevo desde la pestaña Subir. Si lo sube un administrador
    // queda publicado; si no, queda pendiente hasta que un administrador lo apruebe.
    fun agregarNuevoCurso(titulo: String, descripcion: String, categoria: String, videoUri: String) {
        val nuevoId = (_cursos.maxOfOrNull { it.id } ?: 0) + 1
        val estado = if (esAdmin) EstadoCurso.APROBADO else EstadoCurso.PENDIENTE
        _cursos.add(Curso(nuevoId, titulo, descripcion, "Nuevo", categoria, estado, videoUri, autor = email))
    }

    fun aprobarCurso(id: Int) = cambiarEstado(id, EstadoCurso.APROBADO)

    fun rechazarCurso(id: Int) = cambiarEstado(id, EstadoCurso.RECHAZADO)

    private fun cambiarEstado(id: Int, estado: EstadoCurso) {
        if (!esAdmin) return
        val indice = _cursos.indexOfFirst { it.id == id }
        if (indice >= 0) _cursos[indice] = _cursos[indice].copy(estado = estado)
    }

    // Cerrar sesion (bueno que mas iba a ser)
    fun cerrarSesion() {
        acabaDeCerrarSesion = true
        viewModelScope.launch { userPreferences.clearSession() }
        email = ""
        password = ""
        esAdmin = false
        fotoPerfil = null
        recordarme = false
        _historialVideos.clear()
    }

    private fun nombreDesde(email: String) =
        email.substringBefore("@").replaceFirstChar { it.uppercase() }
}
