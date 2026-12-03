package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.model.FakeDatabase

@Composable
fun RecetaScreen(navController: NavController, cursoId: Int) {
    val receta = remember(cursoId) { FakeDatabase.recetaDe(cursoId) }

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

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a Cursos")
        }
    }
}

@Composable
private fun SeccionReceta(titulo: String, contenido: String) {
    Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
    Text(text = contenido, modifier = Modifier.padding(vertical = 8.dp))
}
