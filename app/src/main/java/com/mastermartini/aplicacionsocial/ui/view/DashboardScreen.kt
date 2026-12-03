package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun DashboardScreen(navController: NavController, viewModel: AuthViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // TÍTULO Y BOTÓN DE TEMA (SOL / LUNA)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cursos y Recetas",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(onClick = { viewModel.toggleTheme() }) {
                Icon(
                    imageVector = if (viewModel.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Alternar Tema",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(viewModel.cursosPublicados, key = { it.id }) { curso ->
                CursoCard(
                    curso = curso,
                    onVerVideo = {
                        viewModel.agregarVideoVisto(curso.titulo)
                        navController.navigate(Rutas.video(curso.id))
                    },
                    onVerReceta = {
                        viewModel.agregarVideoVisto("Leyó receta: ${curso.titulo}")
                        navController.navigate(Rutas.receta(curso.id))
                    }
                )
            }
        }
    }
}

@Composable
private fun CursoCard(
    curso: Curso,
    onVerVideo: () -> Unit,
    onVerReceta: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Etiqueta visual para destacar la Categoría (Panadería, Food Service, etc.)
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = curso.categoria,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(text = curso.titulo, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = curso.descripcion, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Duración: ${curso.duracion}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onVerVideo, modifier = Modifier.weight(1f)) {
                    Text("Ver Video")
                }
                OutlinedButton(onClick = onVerReceta, modifier = Modifier.weight(1f)) {
                    Text("Ver Receta")
                }
            }
        }
    }
}