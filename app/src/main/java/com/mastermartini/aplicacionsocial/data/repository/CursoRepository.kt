package com.mastermartini.aplicacionsocial.data.repository

import com.mastermartini.aplicacionsocial.data.local.CursoDao
import com.mastermartini.aplicacionsocial.data.local.aEntidad
import com.mastermartini.aplicacionsocial.data.local.aModelo
import com.mastermartini.aplicacionsocial.data.remote.CursoRequest
import com.mastermartini.aplicacionsocial.data.remote.CursosApi
import com.mastermartini.aplicacionsocial.data.remote.EstadoRequest
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.remote.RetrofitClient
import com.mastermartini.aplicacionsocial.data.remote.aModelo
import com.mastermartini.aplicacionsocial.data.remote.llamar
import com.mastermartini.aplicacionsocial.data.remote.mapear
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.model.Receta
import com.mastermartini.aplicacionsocial.model.Rol

// desdeCache = true cuando el servidor no respondió y se muestran los últimos datos guardados
data class ListaCursos(val cursos: List<Curso>, val desdeCache: Boolean)

class CursoRepository(
    private val api: CursosApi = RetrofitClient.cursosApi,
    private val dao: CursoDao? = null
) {
    // Primero intenta el backend y actualiza el caché. Si falla, usa el caché local.
    suspend fun listar(): Resultado<ListaCursos> {
        val remoto = llamar { api.listar() }.mapear { lista -> lista.map { it.aModelo() } }
        return when (remoto) {
            is Resultado.Exito -> {
                // Un fallo del caché no debe romper la carga normal
                runCatching { dao?.reemplazar(remoto.datos.map { it.aEntidad() }) }
                Resultado.Exito(ListaCursos(remoto.datos, desdeCache = false))
            }
            is Resultado.Error -> {
                val guardados = runCatching { dao?.obtenerTodos() }.getOrNull().orEmpty()
                if (guardados.isEmpty()) remoto
                else Resultado.Exito(ListaCursos(guardados.map { it.aModelo() }, desdeCache = true))
            }
        }
    }

    suspend fun limpiarCache() {
        runCatching { dao?.borrarTodos() }
    }

    suspend fun crear(
        rol: Rol,
        titulo: String,
        descripcion: String,
        categoria: String,
        videoUrl: String,
        autorEmail: String
    ): Resultado<Curso> =
        llamar {
            api.crear(
                rol.name,
                CursoRequest(titulo, descripcion, "Nuevo", categoria, videoUrl, autorEmail)
            )
        }.mapear { it.aModelo() }

    suspend fun cambiarEstado(id: Int, rol: Rol, estado: EstadoCurso): Resultado<Curso> =
        llamar { api.cambiarEstado(id.toLong(), rol.name, EstadoRequest(estado.name)) }
            .mapear { it.aModelo() }

    suspend fun receta(cursoId: Int): Resultado<Receta> =
        llamar { api.receta(cursoId.toLong()) }.mapear { it.aModelo() }
}