package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.categoriaTexto
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun DashboardScreen(navController: NavController, viewModel: AuthViewModel) {
    LaunchedEffect(Unit) { viewModel.cargarCursos() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dash_titulo),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(onClick = { viewModel.toggleTheme() }) {
                Icon(
                    imageVector = if (viewModel.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = stringResource(R.string.dash_cambiar_tema),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (viewModel.sinConexion) {
            Text(
                text = stringResource(R.string.cursos_sin_conexion),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(viewModel.cursosPublicados, key = { it.id }) { curso ->
                val textoHistorialReceta = stringResource(R.string.historial_leyo_receta, curso.titulo)
                CursoCard(
                    curso = curso,
                    onVerVideo = {
                        viewModel.agregarVideoVisto(curso.titulo)
                        navController.navigate(Rutas.video(curso.id))
                    },
                    onVerReceta = {
                        viewModel.agregarVideoVisto(textoHistorialReceta)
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
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = curso.categoria.categoriaTexto(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(text = curso.titulo, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = curso.descripcion, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.dash_duracion, curso.duracion),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onVerVideo, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.dash_ver_video))
                }
                OutlinedButton(onClick = onVerReceta, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.dash_ver_receta))
                }
            }
        }
    }
}