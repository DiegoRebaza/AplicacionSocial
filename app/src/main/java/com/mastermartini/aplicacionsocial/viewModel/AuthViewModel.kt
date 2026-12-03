package com.mastermartini.aplicacionsocial.viewModel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.data.FotoPerfilStorage
import com.mastermartini.aplicacionsocial.data.SesionGuardada
import com.mastermartini.aplicacionsocial.data.UserPreferences
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.repository.CursoRepository
import com.mastermartini.aplicacionsocial.data.repository.UsuarioRepository
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.model.Rol
import com.mastermartini.aplicacionsocial.model.Usuario
import com.mastermartini.aplicacionsocial.util.Mensaje
import com.mastermartini.aplicacionsocial.util.Validadores
import com.mastermartini.aplicacionsocial.data.local.AppDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AuthViewModel @JvmOverloads constructor(
    application: Application,
    private val userPreferences: UserPreferences = UserPreferences(application),
    private val usuarioRepo: UsuarioRepository = UsuarioRepository(),
    private val cursoRepo: CursoRepository =
        CursoRepository(dao = AppDatabase.obtener(application).cursoDao()),
    private val fotoStorage: FotoPerfilStorage = FotoPerfilStorage(application)
) : AndroidViewModel(application) {

    val sesionGuardada: Flow<SesionGuardada?> = userPreferences.sesionFlow

    // ---------- Tema ----------
    var isDarkMode by mutableStateOf(false)
        private set

    fun toggleTheme() {
        isDarkMode = !isDarkMode
    }

    // ---------- Formulario (login / registro) ----------
    var nombre by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var nombreError by mutableStateOf<Int?>(null)
        private set
    var emailError by mutableStateOf<Int?>(null)
        private set
    var passwordError by mutableStateOf<Int?>(null)
        private set
    var mensajeGlobal by mutableStateOf<Mensaje?>(null)
        private set
    var recordarme by mutableStateOf(false)
        private set
    var cargando by mutableStateOf(false)
        private set

    // ---------- Sesión y perfil ----------
    var usuarioId by mutableStateOf<Long?>(null)
        private set
    var usuarioLogueado by mutableStateOf("Usuario")
        private set
    var rol by mutableStateOf(Rol.USUARIO)
        private set
    var fotoPerfil by mutableStateOf<Bitmap?>(null)
        private set
    var errorFoto by mutableStateOf(false)
        private set
    var acabaDeCerrarSesion by mutableStateOf(false)
        private set

    val esAdmin: Boolean get() = rol == Rol.ADMIN
    val puedeModerar: Boolean get() = rol == Rol.ADMIN || rol == Rol.MODERADOR

    private val _historialVideos = mutableStateListOf<String>()
    val historialVideos: List<String> = _historialVideos

    // ---------- Edición de perfil ----------
    var perfilNombreError by mutableStateOf<Int?>(null)
        private set
    var perfilPasswordError by mutableStateOf<Int?>(null)
        private set
    var perfilExito by mutableStateOf(false)
        private set
    var perfilError by mutableStateOf<String?>(null)
        private set

    // ---------- Cursos ----------
    private val _cursos = mutableStateListOf<Curso>()
    var cargandoCursos by mutableStateOf(false)
        private set
    var errorCursos by mutableStateOf<String?>(null)
        private set

    val cursosPublicados: List<Curso>
        get() = _cursos.filter { it.estado == EstadoCurso.APROBADO }

    val cursosPendientes: List<Curso>
        get() = _cursos.filter { it.estado == EstadoCurso.PENDIENTE }

    val misVideos: List<Curso>
        get() = if (email.isEmpty()) emptyList() else _cursos.filter { it.autor == email }

    fun cursoPorId(id: Int): Curso? = _cursos.firstOrNull { it.id == id }

    var sinConexion by mutableStateOf(false)
        private set

    fun cargarCursos() {
        viewModelScope.launch {
            cargandoCursos = true
            when (val r = cursoRepo.listar()) {
                is Resultado.Exito -> {
                    _cursos.clear()
                    _cursos.addAll(r.datos.cursos)
                    sinConexion = r.datos.desdeCache
                    errorCursos = null
                }
                is Resultado.Error -> errorCursos = r.mensaje
            }
            cargandoCursos = false
        }
    }

    // ---------- Eventos del formulario ----------
    fun onNombreChange(value: String) {
        nombre = value
        nombreError = Validadores.nombre(value)
    }

    fun onEmailChange(value: String) {
        email = value
        emailError = Validadores.email(value)
    }

    fun onPasswordChange(value: String) {
        password = value
        passwordError = Validadores.password(value)
    }

    fun onRecordarmeChange(value: Boolean) {
        recordarme = value
    }

    // ---------- Autenticación ----------
    fun login(onExito: () -> Unit) {
        emailError = Validadores.email(email)
        passwordError = Validadores.password(password)
        if (emailError != null || passwordError != null) return

        viewModelScope.launch {
            cargando = true
            mensajeGlobal = null
            when (val r = usuarioRepo.login(email, password)) {
                is Resultado.Exito -> {
                    aplicarSesion(r.datos)
                    if (recordarme) {
                        userPreferences.guardarSesion(
                            SesionGuardada(r.datos.id, r.datos.nombre, r.datos.email, r.datos.rol)
                        )
                    }
                    password = ""
                    cargarCursos()
                    onExito()
                }
                is Resultado.Error -> mensajeGlobal = Mensaje.Texto(r.mensaje)
            }
            cargando = false
        }
    }

    // Restaura la sesión guardada (auto-login)
    fun restaurarSesion(sesion: SesionGuardada) {
        email = sesion.email
        usuarioId = sesion.id
        usuarioLogueado = sesion.nombre
        rol = sesion.rol
        acabaDeCerrarSesion = false
        cargarCursos()
        cargarFoto()
    }

    fun registrar(onExito: () -> Unit) {
        nombreError = Validadores.nombre(nombre)
        emailError = Validadores.email(email)
        passwordError = Validadores.password(password)
        if (nombreError != null || emailError != null || passwordError != null) return

        viewModelScope.launch {
            cargando = true
            mensajeGlobal = null
            when (val r = usuarioRepo.registrar(nombre, email, password)) {
                is Resultado.Exito -> {
                    mensajeGlobal = Mensaje.Res(R.string.msg_registro_ok)
                    password = "" // no se arrastra la contraseña al login
                    onExito()
                }
                is Resultado.Error -> mensajeGlobal = Mensaje.Texto(r.mensaje)
            }
            cargando = false
        }
    }

    private fun aplicarSesion(usuario: Usuario) {
        usuarioId = usuario.id
        usuarioLogueado = usuario.nombre
        rol = usuario.rol
        acabaDeCerrarSesion = false
        cargarFoto()
    }

    fun cerrarSesion() {
        acabaDeCerrarSesion = true
        viewModelScope.launch { userPreferences.clearSession() }
        usuarioId = null
        usuarioLogueado = "Usuario"
        nombre = ""
        email = ""
        password = ""
        nombreError = null
        emailError = null
        passwordError = null
        rol = Rol.USUARIO
        fotoPerfil = null
        errorFoto = false
        recordarme = false
        mensajeGlobal = null
        _historialVideos.clear()
        viewModelScope.launch { cursoRepo.limpiarCache() }
        sinConexion = false
        _cursos.clear()
        limpiarEstadoPerfil()
    }

    // ---------- Foto de perfil ----------
    fun onFotoSeleccionada(uri: Uri) {
        val id = usuarioId ?: return
        viewModelScope.launch {
            if (fotoStorage.guardar(id, uri)) {
                fotoPerfil = fotoStorage.cargar(id)
                errorFoto = false
            } else {
                errorFoto = true
            }
        }
    }

    private fun cargarFoto() {
        val id = usuarioId ?: return
        viewModelScope.launch { fotoPerfil = fotoStorage.cargar(id) }
    }

    // ---------- Edición de perfil ----------
    fun limpiarEstadoPerfil() {
        perfilNombreError = null
        perfilPasswordError = null
        perfilExito = false
        perfilError = null
    }

    fun actualizarPerfil(nuevoNombre: String, nuevaPassword: String) {
        val id = usuarioId ?: return
        perfilNombreError = Validadores.nombre(nuevoNombre)
        perfilPasswordError = Validadores.passwordOpcional(nuevaPassword)
        if (perfilNombreError != null || perfilPasswordError != null) return

        viewModelScope.launch {
            cargando = true
            perfilExito = false
            perfilError = null
            when (val r = usuarioRepo.actualizar(id, nuevoNombre.trim(), nuevaPassword.ifBlank { null })) {
                is Resultado.Exito -> {
                    usuarioLogueado = r.datos.nombre
                    perfilExito = true
                    // Si hay sesión guardada, actualiza también el nombre guardado
                    val guardada = userPreferences.sesionFlow.first()
                    if (guardada != null && guardada.id == id) {
                        userPreferences.guardarSesion(guardada.copy(nombre = r.datos.nombre))
                    }
                }
                is Resultado.Error -> perfilError = r.mensaje
            }
            cargando = false
        }
    }

    // ---------- Videos / cursos ----------
    fun agregarVideoVisto(titulo: String) {
        if (titulo !in _historialVideos) _historialVideos.add(titulo)
    }

    // El backend decide el estado según el rol: ADMIN, MODERADOR y EMPRESA publican directo
    fun agregarNuevoCurso(
        titulo: String,
        descripcion: String,
        categoria: String,
        videoUri: String,
        onResultado: (exito: Boolean, mensaje: Mensaje) -> Unit
    ) {
        viewModelScope.launch {
            when (val r = cursoRepo.crear(rol, titulo, descripcion, categoria, videoUri, email)) {
                is Resultado.Exito -> {
                    _cursos.add(r.datos)
                    val publicado = r.datos.estado == EstadoCurso.APROBADO
                    onResultado(
                        true,
                        Mensaje.Res(if (publicado) R.string.msg_publicado else R.string.msg_enviado_revision)
                    )
                }
                is Resultado.Error -> onResultado(false, Mensaje.Texto(r.mensaje))
            }
        }
    }

    fun aprobarCurso(id: Int) = cambiarEstado(id, EstadoCurso.APROBADO)

    fun rechazarCurso(id: Int) = cambiarEstado(id, EstadoCurso.RECHAZADO)

    private fun cambiarEstado(id: Int, estado: EstadoCurso) {
        if (!puedeModerar) return
        viewModelScope.launch {
            when (val r = cursoRepo.cambiarEstado(id, rol, estado)) {
                is Resultado.Exito -> {
                    val indice = _cursos.indexOfFirst { it.id == id }
                    if (indice >= 0) _cursos[indice] = r.datos
                }
                is Resultado.Error -> errorCursos = r.mensaje
            }
        }
    }
}