package com.mastermartini.aplicacionsocial.data.repository

import com.mastermartini.aplicacionsocial.data.local.CursoDao
import com.mastermartini.aplicacionsocial.data.local.CursoEntity
import com.mastermartini.aplicacionsocial.data.remote.CursoDto
import com.mastermartini.aplicacionsocial.data.remote.CursoRequest
import com.mastermartini.aplicacionsocial.data.remote.CursosApi
import com.mastermartini.aplicacionsocial.data.remote.EstadoRequest
import com.mastermartini.aplicacionsocial.data.remote.RecetaDto
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.exitoOFalla
import com.mastermartini.aplicacionsocial.model.Categoria
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.model.Receta
import com.mastermartini.aplicacionsocial.model.Rol
import com.mastermartini.aplicacionsocial.respuestaError
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class CursoRepositoryTest {

    // Se mockean la red (API) y la base local (DAO). El repositorio real es lo que se prueba.
    private val api = mockk<CursosApi>()
    private val dao = mockk<CursoDao>()
    private val repo = CursoRepository(api, dao)

    private fun dto(id: Long, estado: String = "APROBADO") = CursoDto(
        id, "Curso $id", "Descripción", "10 min", "Heladería",
        estado, "https://youtu.be/dQw4w9WgXcQ", "empresa@test.com"
    )

    private fun entidad(id: Int) = CursoEntity(
        id, "Guardado $id", "Desc", "10 min", "Retail", "APROBADO", null, "x@test.com"
    )

    // ----- listar -----
    @Test
    fun listar_conServidor_devuelveCursosYActualizaElCache() = runTest {
        coEvery { api.listar(any()) } returns Response.success(listOf(dto(1), dto(2)))
        coJustRun { dao.reemplazar(any()) }

        val lista = repo.listar().exitoOFalla()

        assertFalse(lista.desdeCache)
        assertEquals(listOf(1, 2), lista.cursos.map { it.id })
        coVerify { dao.reemplazar(match { it.size == 2 && it[0].id == 1 }) }
    }

    @Test
    fun listar_camposNulosEnElBackend_usanValoresPorDefecto() = runTest {
        coEvery { api.listar(any()) } returns
                Response.success(listOf(CursoDto(3, null, null, null, null, null, null, null)))
        coJustRun { dao.reemplazar(any()) }

        val curso = repo.listar().exitoOFalla().cursos.single()

        assertEquals("", curso.titulo)
        assertEquals(Categoria.GENERAL, curso.categoria)
        assertEquals(EstadoCurso.PENDIENTE, curso.estado)
        assertNull(curso.videoUri)
    }

    @Test
    fun listar_estadoDesconocido_seTrataComoPendiente() = runTest {
        coEvery { api.listar(any()) } returns Response.success(listOf(dto(1, "XYZ")))
        coJustRun { dao.reemplazar(any()) }

        assertEquals(EstadoCurso.PENDIENTE, repo.listar().exitoOFalla().cursos.single().estado)
    }

    @Test
    fun listar_sinConexionConCache_devuelveLosCursosGuardados() = runTest {
        coEvery { api.listar(any()) } throws IOException("sin red")
        coEvery { dao.obtenerTodos() } returns listOf(entidad(7))

        val lista = repo.listar().exitoOFalla()

        assertTrue(lista.desdeCache)
        assertEquals("Guardado 7", lista.cursos.single().titulo)
        coVerify(exactly = 0) { dao.reemplazar(any()) }
    }

    @Test
    fun listar_sinConexionYSinCache_devuelveError() = runTest {
        coEvery { api.listar(any()) } throws IOException("sin red")
        coEvery { dao.obtenerTodos() } returns emptyList()

        assertEquals(Resultado.Error("Sin conexión con el servidor"), repo.listar())
    }

    @Test
    fun listar_fallaElCache_noRompeLaCargaRemota() = runTest {
        coEvery { api.listar(any()) } returns Response.success(listOf(dto(1)))
        coEvery { dao.reemplazar(any()) } throws IllegalStateException("db corrupta")

        val lista = repo.listar().exitoOFalla()

        assertFalse(lista.desdeCache)
        assertEquals(1, lista.cursos.size)
    }

    @Test
    fun listar_sinDao_funcionaSoloConElServidor() = runTest {
        coEvery { api.listar(any()) } returns Response.success(listOf(dto(1)))

        val lista = CursoRepository(api).listar().exitoOFalla()

        assertEquals(1, lista.cursos.size)
    }

    @Test
    fun limpiarCache_borraLaTablaLocal() = runTest {
        coJustRun { dao.borrarTodos() }

        repo.limpiarCache()

        coVerify { dao.borrarTodos() }
    }

    // ----- crear -----
    @Test
    fun crear_enviaElRolYLosDatosAlBackend() = runTest {
        val peticion = slot<CursoRequest>()
        coEvery { api.crear("EMPRESA", capture(peticion)) } returns Response.success(dto(9, "APROBADO"))

        val curso = repo.crear(
            Rol.EMPRESA, "Mi video", "Descripción", Categoria.RETAIL,
            "https://youtu.be/dQw4w9WgXcQ", "empresa@test.com"
        ).exitoOFalla()

        assertEquals(9, curso.id)
        assertEquals("Mi video", peticion.captured.titulo)
        assertEquals(Categoria.RETAIL, peticion.captured.categoria)
        assertEquals("empresa@test.com", peticion.captured.autorEmail)
    }

    @Test
    fun crear_errorDelBackend_devuelveElMensaje() = runTest {
        coEvery { api.crear(any(), any()) } returns respuestaError(400, "titulo: no debe estar vacío")

        val r = repo.crear(Rol.USUARIO, "", "d", "c", "u", "e")

        assertEquals(Resultado.Error("titulo: no debe estar vacío"), r)
    }

    // ----- cambiarEstado -----
    @Test
    fun cambiarEstado_comoModerador_devuelveElCursoActualizado() = runTest {
        coEvery {
            api.cambiarEstado(5L, "MODERADOR", EstadoRequest("APROBADO"))
        } returns Response.success(dto(5, "APROBADO"))

        val curso = repo.cambiarEstado(5, Rol.MODERADOR, EstadoCurso.APROBADO).exitoOFalla()

        assertEquals(EstadoCurso.APROBADO, curso.estado)
    }

    @Test
    fun cambiarEstado_sinPermiso_devuelveElErrorDelBackend() = runTest {
        coEvery { api.cambiarEstado(any(), any(), any()) } returns
                respuestaError(403, "Solo moderador o administrador")

        val r = repo.cambiarEstado(5, Rol.USUARIO, EstadoCurso.APROBADO)

        assertEquals(Resultado.Error("Solo moderador o administrador"), r)
    }

    // ----- receta -----
    @Test
    fun receta_existente_seConvierteAlModelo() = runTest {
        coEvery { api.receta(2L) } returns
                Response.success(RecetaDto(1, 2, "Bases", listOf("Leche"), listOf("Mezclar")))

        val receta = repo.receta(2).exitoOFalla()

        assertEquals(Receta("Bases", listOf("Leche"), listOf("Mezclar")), receta)
    }

    @Test
    fun receta_inexistente_devuelveErrorSinReceta() = runTest {
        coEvery { api.receta(99L) } returns respuestaError(404, "Sin receta")

        assertEquals(Resultado.Error("Sin receta"), repo.receta(99))
    }
}