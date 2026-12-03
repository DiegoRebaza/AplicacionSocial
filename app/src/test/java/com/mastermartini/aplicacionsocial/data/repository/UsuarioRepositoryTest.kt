package com.mastermartini.aplicacionsocial.data.repository

import com.mastermartini.aplicacionsocial.data.remote.ConfirmarRecuperacionRequest
import com.mastermartini.aplicacionsocial.data.remote.LoginRequest
import com.mastermartini.aplicacionsocial.data.remote.RecuperarRequest
import com.mastermartini.aplicacionsocial.data.remote.RegisterRequest
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.remote.UpdateRequest
import com.mastermartini.aplicacionsocial.data.remote.UsuarioResponse
import com.mastermartini.aplicacionsocial.data.remote.UsuariosApi
import com.mastermartini.aplicacionsocial.exitoOFalla
import com.mastermartini.aplicacionsocial.model.Rol
import com.mastermartini.aplicacionsocial.model.Usuario
import com.mastermartini.aplicacionsocial.respuestaError
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryTest {

    // Se mockea la API (la red). El repositorio real es lo que se prueba.
    private val api = mockk<UsuariosApi>()
    private val repo = UsuarioRepository(api)

    @Test
    fun login_credencialesCorrectas_devuelveUsuarioDelModelo() = runTest {
        coEvery { api.login(LoginRequest("antonia@test.com", "123456")) } returns
                Response.success(UsuarioResponse(4, "Antonia Jara", "antonia@test.com", Rol.USUARIO))

        val r = repo.login("antonia@test.com", "123456")

        assertEquals(Usuario(4, "Antonia Jara", "antonia@test.com", Rol.USUARIO), r.exitoOFalla())
    }

    @Test
    fun login_adminConservaSuRol() = runTest {
        coEvery { api.login(any()) } returns
                Response.success(UsuarioResponse(1, "Administrador", "admin@test.com", Rol.ADMIN))

        assertEquals(Rol.ADMIN, repo.login("admin@test.com", "123456").exitoOFalla().rol)
    }

    @Test
    fun login_passwordIncorrecta_devuelveErrorDelBackend() = runTest {
        coEvery { api.login(any()) } returns respuestaError(401, "Credenciales inválidas")

        val r = repo.login("antonia@test.com", "clave_mala")

        assertEquals(Resultado.Error("Credenciales inválidas"), r)
    }

    @Test
    fun login_servidorCaido_devuelveErrorDeConexion() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        assertEquals(Resultado.Error("Sin conexión con el servidor"), repo.login("a@b.cl", "123456"))
    }

    @Test
    fun registrar_usuarioNuevo_devuelveUsuarioConRolUsuario() = runTest {
        coEvery { api.register(RegisterRequest("Ana", "ana@test.com", "abcdef")) } returns
                Response.success(UsuarioResponse(10, "Ana", "ana@test.com", Rol.USUARIO))

        val usuario = repo.registrar("Ana", "ana@test.com", "abcdef").exitoOFalla()

        assertEquals(10L, usuario.id)
        assertEquals(Rol.USUARIO, usuario.rol)
    }

    @Test
    fun registrar_emailDuplicado_devuelveErrorDelBackend() = runTest {
        coEvery { api.register(any()) } returns respuestaError(409, "El usuario ya existe")

        val r = repo.registrar("Otra", "antonia@test.com", "999999")

        assertEquals(Resultado.Error("El usuario ya existe"), r)
    }

    @Test
    fun solicitarRecuperacion_emailRegistrado_devuelveElCodigo() = runTest {
        coEvery { api.recuperar(RecuperarRequest("antonia@test.com")) } returns
                Response.success(mapOf("mensaje" to "Código generado", "codigo" to "123456"))

        val datos = repo.solicitarRecuperacion("antonia@test.com").exitoOFalla()

        assertEquals("123456", datos["codigo"])
    }

    @Test
    fun solicitarRecuperacion_emailInexistente_devuelveError() = runTest {
        coEvery { api.recuperar(any()) } returns respuestaError(404, "Email no registrado")

        assertEquals(
            Resultado.Error("Email no registrado"),
            repo.solicitarRecuperacion("noexiste@test.com")
        )
    }

    @Test
    fun confirmarRecuperacion_codigoInvalido_devuelveError() = runTest {
        coEvery {
            api.confirmarRecuperacion(ConfirmarRecuperacionRequest("a@test.com", "000000", "nueva123"))
        } returns respuestaError(400, "Código inválido o expirado")

        val r = repo.confirmarRecuperacion("a@test.com", "000000", "nueva123")

        assertEquals(Resultado.Error("Código inválido o expirado"), r)
    }

    @Test
    fun actualizar_sinCambiarPassword_enviaPasswordNula() = runTest {
        coEvery { api.actualizar(4L, UpdateRequest("Antonia J.", null)) } returns
                Response.success(UsuarioResponse(4, "Antonia J.", "antonia@test.com", Rol.USUARIO))

        val usuario = repo.actualizar(4L, "Antonia J.", null).exitoOFalla()

        assertEquals("Antonia J.", usuario.nombre)
    }
}