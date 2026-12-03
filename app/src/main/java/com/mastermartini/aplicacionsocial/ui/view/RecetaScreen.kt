package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.model.Receta
import com.mastermartini.aplicacionsocial.viewModel.RecetaUiState
import com.mastermartini.aplicacionsocial.viewModel.RecetaViewModel

@Composable
fun RecetaScreen(
    navController: NavController,
    cursoId: Int,
    viewModel: RecetaViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(cursoId) { viewModel.cargar(cursoId) }

    Crossfade(targetState = estado, label = "estadoReceta") { actual ->
        when (actual) {
            RecetaUiState.Cargando -> Centrado { CircularProgressIndicator() }

            is RecetaUiState.Exito -> ContenidoReceta(actual.receta) { navController.popBackStack() }

            RecetaUiState.SinReceta -> Centrado {
                Text("Este curso aún no tiene receta.", color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Volver a Cursos") }
            }

            is RecetaUiState.Error -> Centrado {
                Text(actual.mensaje, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.cargar(cursoId) }) { Text("Reintentar") }
            }
        }
    }
}

@Composable
private fun Centrado(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = contenido
    )
}

@Composable
private fun ContenidoReceta(receta: Receta, onVolver: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Receta: ${receta.titulo}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        SeccionReceta(
            titulo = "Ingredientes",
            contenido = receta.ingredientes.joinToString("\n") { "• $it" }
        )

        Spacer(modifier = Modifier.height(16.dp))

        SeccionReceta(
            titulo = "Preparación",
            contenido = receta.pasos.mapIndexed { i, paso -> "${i + 1}. $paso" }.joinToString("\n")
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver a Cursos")
        }
    }
}

@Composable
private fun SeccionReceta(titulo: String, contenido: String) {
    Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
    Text(text = contenido, modifier = Modifier.padding(vertical = 8.dp))
}