package com.mastermartini.aplicacionsocial.viewModel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import com.mastermartini.aplicacionsocial.MainDispatcherRule
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.data.FotoPerfilStorage
import com.mastermartini.aplicacionsocial.data.SesionGuardada
import com.mastermartini.aplicacionsocial.data.UserPreferences
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.repository.CursoRepository
import com.mastermartini.aplicacionsocial.data.repository.ListaCursos
import com.mastermartini.aplicacionsocial.data.repository.UsuarioRepository
import com.mastermartini.aplicacionsocial.model.Categoria
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.model.Rol
import com.mastermartini.aplicacionsocial.model.Usuario
import com.mastermartini.aplicacionsocial.util.Mensaje
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    // Se mockea todo lo que depende de Android o de la red; el ViewModel real es lo que se prueba
    private val prefs = mockk<UserPreferences>(relaxed = true)
    private val usuarioRepo = mockk<UsuarioRepository>()
    private val cursoRepo = mockk<CursoRepository>()
    private val fotoStorage = mockk<FotoPerfilStorage>()
    private lateinit var vm: AuthViewModel

    private val emailPrueba = "antonia@test.com"

    @Before
    fun setUp() {
        every { prefs.sesionFlow } returns flowOf(null)
        stubListar(emptyList())
        coJustRun { cursoRepo.limpiarCache() }
        coEvery { fotoStorage.cargar(any()) } returns null
        vm = AuthViewModel(mockk<Application>(relaxed = true), prefs, usuarioRepo, cursoRepo, fotoStorage)
    }

    // ---------- helpers ----------
    private fun usuario(rol: Rol = Rol.USUARIO) = Usuario(1, "Antonia Jara", emailPrueba, rol)

    private fun curso(id: Int, estado: EstadoCurso, autor: String = "") = Curso(
        id, "Curso $id", "Desc", "10 min", Categoria.HELADERIA,
        estado, "https://youtu.be/dQw4w9WgXcQ", autor
    )

    private fun stubListar(cursos: List<Curso>, desdeCache: Boolean = false) {
        coEvery { cursoRepo.listar() } returns Resultado.Exito(ListaCursos(cursos, desdeCache))
    }

    private fun iniciarSesion(rol: Rol = Rol.USUARIO, recordarme: Boolean = false) {
        coEvery { usuarioRepo.login(emailPrueba, "123456") } returns Resultado.Exito(usuario(rol))
        vm.onEmailChange(emailPrueba)
        vm.onPasswordChange("123456")
        vm.onRecordarmeChange(recordarme)
        vm.login { }
    }

    // ---------- formulario en vivo ----------
    @Test
    fun onEmailChange_validaMientrasEscribe() {
        vm.onEmailChange("no-es-email")
        assertEquals(R.string.err_email, vm.emailError)

        vm.onEmailChange(emailPrueba)
        assertNull(vm.emailError)
    }

    @Test
    fun toggleTheme_alternaEntreClaroYOscuro() {
        assertFalse(vm.isDarkMode)
        vm.toggleTheme()
        assertTrue(vm.isDarkMode)
        vm.toggleTheme()
        assertFalse(vm.isDarkMode)
    }

    // ---------- login ----------
    @Test
    fun login_conEmailInvalido_marcaErrorYNoLlamaAlServidor() {
        var llamado = false
        vm.onEmailChange("no-es-email")
        vm.onPasswordChange("123456")

        vm.login { llamado = true }

        assertEquals(R.string.err_email, vm.emailError)
        assertFalse(llamado)
        coVerify(exactly = 0) { usuarioRepo.login(any(), any()) }
    }

    @Test
    fun login_conPasswordCorta_marcaErrorYNoLlamaAlServidor() {
        vm.onEmailChange(emailPrueba)
        vm.onPasswordChange("123")

        vm.login { }

        assertEquals(R.string.err_password, vm.passwordError)
        coVerify(exactly = 0) { usuarioRepo.login(any(), any()) }
    }

    @Test
    fun login_exitoso_cargaLaSesionYNavega() {
        var llamado = false
        coEvery { usuarioRepo.login(emailPrueba, "123456") } returns Resultado.Exito(usuario())
        vm.onEmailChange(emailPrueba)
        vm.onPasswordChange("123456")

        vm.login { llamado = true }

        assertTrue(llamado)
        assertEquals("Antonia Jara", vm.usuarioLogueado)
        assertEquals(1L, vm.usuarioId)
        assertEquals("", vm.password) // la contraseña no se conserva
        assertFalse(vm.cargando)
        coVerify { cursoRepo.listar() }
    }

    @Test
    fun login_credencialesIncorrectas_muestraElMensajeDelBackend() {
        var llamado = false
        coEvery { usuarioRepo.login(any(), any()) } returns Resultado.Error("Credenciales inválidas")
        vm.onEmailChange(emailPrueba)
        vm.onPasswordChange("clave_mala")

        vm.login { llamado = true }

        assertEquals(Mensaje.Texto("Credenciales inválidas"), vm.mensajeGlobal)
        assertFalse(llamado)
        assertNull(vm.usuarioId)
        assertFalse(vm.cargando)
    }

    @Test
    fun login_conRecordarme_guardaLaSesion() {
        iniciarSesion(recordarme = true)

        coVerify { prefs.guardarSesion(SesionGuardada(1, "Antonia Jara", emailPrueba, Rol.USUARIO)) }
    }

    @Test
    fun login_sinRecordarme_noGuardaLaSesion() {
        iniciarSesion(recordarme = false)

        coVerify(exactly = 0) { prefs.guardarSesion(any()) }
    }

    @Test
    fun roles_soloAdminYModeradorPuedenModerar() {
        iniciarSesion(Rol.USUARIO)
        assertFalse(vm.puedeModerar)

        iniciarSesion(Rol.EMPRESA)
        assertFalse(vm.puedeModerar)

        iniciarSesion(Rol.MODERADOR)
        assertTrue(vm.puedeModerar)
        assertFalse(vm.esAdmin)

        iniciarSesion(Rol.ADMIN)
        assertTrue(vm.puedeModerar)
        assertTrue(vm.esAdmin)
    }

    // ---------- sesión guardada ----------
    @Test
    fun restaurarSesion_cargaLosDatosGuardados() {
        vm.restaurarSesion(SesionGuardada(7, "Diego Rebaza", "diego@test.com", Rol.MODERADOR))

        assertEquals(7L, vm.usuarioId)
        assertEquals("Diego Rebaza", vm.usuarioLogueado)
        assertEquals("diego@test.com", vm.email)
        assertTrue(vm.puedeModerar)
        assertFalse(vm.acabaDeCerrarSesion)
    }

    @Test
    fun cerrarSesion_limpiaElEstadoYLosDatosLocales() {
        iniciarSesion(Rol.ADMIN, recordarme = true)
        vm.agregarVideoVisto("Curso 1")

        vm.cerrarSesion()

        assertNull(vm.usuarioId)
        assertEquals("", vm.email)
        assertEquals(Rol.USUARIO, vm.rol)
        assertTrue(vm.historialVideos.isEmpty())
        assertTrue(vm.cursosPublicados.isEmpty())
        assertTrue(vm.acabaDeCerrarSesion)
        coVerify { prefs.clearSession() }
        coVerify { cursoRepo.limpiarCache() }
    }

    // ---------- registro ----------
    @Test
    fun registrar_conCamposVacios_marcaTodosLosErrores() {
        var llamado = false

        vm.registrar { llamado = true }

        assertEquals(R.string.err_nombre, vm.nombreError)
        assertEquals(R.string.err_email, vm.emailError)
        assertEquals(R.string.err_password, vm.passwordError)
        assertFalse(llamado)
        coVerify(exactly = 0) { usuarioRepo.registrar(any(), any(), any()) }
    }

    @Test
    fun registrar_exitoso_avisaYLimpiaLaPassword() {
        var llamado = false
        coEvery { usuarioRepo.registrar("Ana", "ana@test.com", "abcdef") } returns
                Resultado.Exito(Usuario(2, "Ana", "ana@test.com", Rol.USUARIO))
        vm.onNombreChange("Ana")
        vm.onEmailChange("ana@test.com")
        vm.onPasswordChange("abcdef")

        vm.registrar { llamado = true }

        assertTrue(llamado)
        assertEquals(Mensaje.Res(R.string.msg_registro_ok), vm.mensajeGlobal)
        assertEquals("", vm.password)
    }

    @Test
    fun registrar_emailDuplicado_muestraElErrorYNoNavega() {
        var llamado = false
        coEvery { usuarioRepo.registrar(any(), any(), any()) } returns Resultado.Error("El usuario ya existe")
        vm.onNombreChange("Otra Persona")
        vm.onEmailChange(emailPrueba)
        vm.onPasswordChange("999999")

        vm.registrar { llamado = true }

        assertEquals(Mensaje.Texto("El usuario ya existe"), vm.mensajeGlobal)
        assertFalse(llamado)
    }

    // ---------- cursos ----------
    @Test
    fun cargarCursos_separaPublicadosYPendientes() {
        stubListar(
            listOf(
                curso(1, EstadoCurso.APROBADO),
                curso(2, EstadoCurso.PENDIENTE),
                curso(3, EstadoCurso.RECHAZADO)
            )
        )

        vm.cargarCursos()

        assertEquals(listOf(1), vm.cursosPublicados.map { it.id })
        assertEquals(listOf(2), vm.cursosPendientes.map { it.id })
        assertFalse(vm.sinConexion)
        assertNull(vm.errorCursos)
    }

    @Test
    fun cargarCursos_desdeCache_activaElAvisoSinConexion() {
        stubListar(listOf(curso(1, EstadoCurso.APROBADO)), desdeCache = true)

        vm.cargarCursos()

        assertTrue(vm.sinConexion)
        assertEquals(1, vm.cursosPublicados.size)
    }

    @Test
    fun cargarCursos_conError_guardaElMensaje() {
        coEvery { cursoRepo.listar() } returns Resultado.Error("Sin conexión con el servidor")

        vm.cargarCursos()

        assertEquals("Sin conexión con el servidor", vm.errorCursos)
        assertFalse(vm.cargandoCursos)
    }

    @Test
    fun misVideos_soloIncluyeLosDelUsuarioLogueado() {
        stubListar(
            listOf(
                curso(1, EstadoCurso.PENDIENTE, autor = emailPrueba),
                curso(2, EstadoCurso.APROBADO, autor = "otro@test.com")
            )
        )

        iniciarSesion()

        assertEquals(listOf(1), vm.misVideos.map { it.id })
    }

    @Test
    fun agregarNuevoCurso_comoUsuario_quedaEnRevision() {
        var resultado: Pair<Boolean, Mensaje>? = null
        iniciarSesion(Rol.USUARIO)
        coEvery {
            cursoRepo.crear(Rol.USUARIO, "Titulo", "Desc", Categoria.HELADERIA, "https://youtu.be/dQw4w9WgXcQ", emailPrueba)
        } returns Resultado.Exito(curso(8, EstadoCurso.PENDIENTE, emailPrueba))

        vm.agregarNuevoCurso("Titulo", "Desc", Categoria.HELADERIA, "https://youtu.be/dQw4w9WgXcQ") { ok, msg ->
            resultado = ok to msg
        }

        assertEquals(true to Mensaje.Res(R.string.msg_enviado_revision), resultado)
        assertTrue(vm.cursosPublicados.isEmpty())
        assertEquals(1, vm.cursosPendientes.size)
    }

    @Test
    fun agregarNuevoCurso_comoEmpresa_quedaPublicado() {
        var resultado: Pair<Boolean, Mensaje>? = null
        iniciarSesion(Rol.EMPRESA)
        coEvery { cursoRepo.crear(Rol.EMPRESA, any(), any(), any(), any(), any()) } returns
                Resultado.Exito(curso(8, EstadoCurso.APROBADO, emailPrueba))

        vm.agregarNuevoCurso("Titulo", "Desc", Categoria.RETAIL, "https://youtu.be/dQw4w9WgXcQ") { ok, msg ->
            resultado = ok to msg
        }

        assertEquals(true to Mensaje.Res(R.string.msg_publicado), resultado)
        assertEquals(1, vm.cursosPublicados.size)
    }

    @Test
    fun agregarNuevoCurso_conErrorDelServidor_notificaElFallo() {
        var resultado: Pair<Boolean, Mensaje>? = null
        iniciarSesion()
        coEvery { cursoRepo.crear(any(), any(), any(), any(), any(), any()) } returns
                Resultado.Error("Sin conexión con el servidor")

        vm.agregarNuevoCurso("T", "D", Categoria.RETAIL, "u") { ok, msg -> resultado = ok to msg }

        assertEquals(false to Mensaje.Texto("Sin conexión con el servidor"), resultado)
    }

    @Test
    fun aprobarCurso_comoUsuario_noHaceNada() {
        iniciarSesion(Rol.USUARIO)

        vm.aprobarCurso(5)

        coVerify(exactly = 0) { cursoRepo.cambiarEstado(any(), any(), any()) }
    }

    @Test
    fun aprobarCurso_comoModerador_pasaElCursoAPublicados() {
        val pendiente = curso(5, EstadoCurso.PENDIENTE)
        stubListar(listOf(pendiente))
        iniciarSesion(Rol.MODERADOR)
        coEvery { cursoRepo.cambiarEstado(5, Rol.MODERADOR, EstadoCurso.APROBADO) } returns
                Resultado.Exito(pendiente.copy(estado = EstadoCurso.APROBADO))

        vm.aprobarCurso(5)

        assertTrue(vm.cursosPendientes.isEmpty())
        assertEquals(listOf(5), vm.cursosPublicados.map { it.id })
    }

    @Test
    fun rechazarCurso_comoAdmin_loSacaDePendientes() {
        val pendiente = curso(5, EstadoCurso.PENDIENTE)
        stubListar(listOf(pendiente))
        iniciarSesion(Rol.ADMIN)
        coEvery { cursoRepo.cambiarEstado(5, Rol.ADMIN, EstadoCurso.RECHAZADO) } returns
                Resultado.Exito(pendiente.copy(estado = EstadoCurso.RECHAZADO))

        vm.rechazarCurso(5)

        assertTrue(vm.cursosPendientes.isEmpty())
        assertTrue(vm.cursosPublicados.isEmpty())
    }

    @Test
    fun agregarVideoVisto_noDuplicaTitulos() {
        vm.agregarVideoVisto("Curso 1")
        vm.agregarVideoVisto("Curso 1")
        vm.agregarVideoVisto("Curso 2")

        assertEquals(listOf("Curso 1", "Curso 2"), vm.historialVideos)
    }

    // ---------- perfil ----------
    @Test
    fun actualizarPerfil_conDatosInvalidos_marcaErroresYNoLlamaAlServidor() {
        iniciarSesion()

        vm.actualizarPerfil("  ", "abc")

        assertEquals(R.string.err_nombre, vm.perfilNombreError)
        assertEquals(R.string.err_password, vm.perfilPasswordError)
        coVerify(exactly = 0) { usuarioRepo.actualizar(any(), any(), any()) }
    }

    @Test
    fun actualizarPerfil_exitoso_actualizaElNombreYLaSesionGuardada() {
        iniciarSesion()
        val guardada = SesionGuardada(1, "Antonia Jara", emailPrueba, Rol.USUARIO)
        every { prefs.sesionFlow } returns flowOf(guardada)
        coEvery { usuarioRepo.actualizar(1L, "Antonia J.", null) } returns
                Resultado.Exito(Usuario(1, "Antonia J.", emailPrueba, Rol.USUARIO))

        vm.actualizarPerfil("  Antonia J. ", "")

        assertEquals("Antonia J.", vm.usuarioLogueado)
        assertTrue(vm.perfilExito)
        coVerify { prefs.guardarSesion(guardada.copy(nombre = "Antonia J.")) }
    }

    @Test
    fun actualizarPerfil_conErrorDelServidor_muestraElMensaje() {
        iniciarSesion()
        coEvery { usuarioRepo.actualizar(any(), any(), any()) } returns Resultado.Error("Usuario no encontrado")

        vm.actualizarPerfil("Nuevo Nombre", "")

        assertEquals("Usuario no encontrado", vm.perfilError)
        assertFalse(vm.perfilExito)
    }

    // ---------- foto de perfil ----------
    @Test
    fun onFotoSeleccionada_guardaYMuestraLaFoto() {
        iniciarSesion()
        val uri = mockk<Uri>()
        val bitmap = mockk<Bitmap>()
        coEvery { fotoStorage.guardar(1L, uri) } returns true
        coEvery { fotoStorage.cargar(1L) } returns bitmap

        vm.onFotoSeleccionada(uri)

        assertSame(bitmap, vm.fotoPerfil)
        assertFalse(vm.errorFoto)
    }

    @Test
    fun onFotoSeleccionada_siNoSePuedeGuardar_marcaError() {
        iniciarSesion()
        val uri = mockk<Uri>()
        coEvery { fotoStorage.guardar(1L, uri) } returns false

        vm.onFotoSeleccionada(uri)

        assertTrue(vm.errorFoto)
        assertNull(vm.fotoPerfil)
    }

    @Test
    fun onFotoSeleccionada_sinSesion_noHaceNada() {
        vm.onFotoSeleccionada(mockk<Uri>())

        coVerify(exactly = 0) { fotoStorage.guardar(any(), any()) }
        assertNotNull(vm) // sin sesión no hay usuarioId, así que no se intenta guardar nada
    }
}