package com.mastermartini.aplicacionsocial.viewModel

import com.mastermartini.aplicacionsocial.MainDispatcherRule
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.repository.CursoRepository
import com.mastermartini.aplicacionsocial.model.Receta
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecetaViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<CursoRepository>()

    @Test
    fun estadoInicial_esCargando() {
        assertEquals(RecetaUiState.Cargando, RecetaViewModel(repo).estado.value)
    }

    @Test
    fun cargar_conReceta_emiteExito() {
        val receta = Receta("Bases de Helado", listOf("Leche"), listOf("Mezclar"))
        coEvery { repo.receta(2) } returns Resultado.Exito(receta)
        val vm = RecetaViewModel(repo)

        vm.cargar(2)

        assertEquals(RecetaUiState.Exito(receta), vm.estado.value)
    }

    @Test
    fun cargar_cursoSinReceta_emiteSinReceta() {
        // Reemplaza al antiguo test de "receta por defecto" de FakeDatabase
        coEvery { repo.receta(99) } returns Resultado.Error("Sin receta")
        val vm = RecetaViewModel(repo)

        vm.cargar(99)

        assertEquals(RecetaUiState.SinReceta, vm.estado.value)
    }

    @Test
    fun cargar_falloDeRed_emiteErrorConElMensaje() {
        coEvery { repo.receta(1) } returns Resultado.Error("Sin conexión con el servidor")
        val vm = RecetaViewModel(repo)

        vm.cargar(1)

        assertEquals(RecetaUiState.Error("Sin conexión con el servidor"), vm.estado.value)
    }

    @Test
    fun reintentar_despuesDeUnError_emiteExito() {
        val receta = Receta("Bases", listOf("Leche"), listOf("Mezclar"))
        coEvery { repo.receta(1) } returns Resultado.Error("Sin conexión con el servidor")
        val vm = RecetaViewModel(repo)
        vm.cargar(1)

        coEvery { repo.receta(1) } returns Resultado.Exito(receta)
        vm.cargar(1)

        assertEquals(RecetaUiState.Exito(receta), vm.estado.value)
    }
}