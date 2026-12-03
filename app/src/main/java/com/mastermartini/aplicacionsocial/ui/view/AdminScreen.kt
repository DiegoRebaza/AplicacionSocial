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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.ui.components.VideoPlayer
import com.mastermartini.aplicacionsocial.ui.components.categoriaTexto
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

// Pantalla de moderación: aprobar o rechazar los videos pendientes
@Composable
fun AdminScreen(viewModel: AuthViewModel) {
    LaunchedEffect(Unit) { viewModel.cargarCursos() }
    val pendientes = viewModel.cursosPendientes

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = stringResource(R.string.admin_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
        )

        if (pendientes.isEmpty()) {
            Text(stringResource(R.string.admin_vacio), color = Color.Gray)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(pendientes, key = { it.id }) { curso ->
                    RevisionCard(
                        curso = curso,
                        onAprobar = { viewModel.aprobarCurso(curso.id) },
                        onRechazar = { viewModel.rechazarCurso(curso.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RevisionCard(
    curso: Curso,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit
) {
    var mostrarVideo by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = curso.categoria.categoriaTexto(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(text = curso.titulo, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = curso.descripcion, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.admin_subido_por, curso.autor),
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))

            // El reproductor solo se crea al pedirlo, para no cargar varios a la vez
            val uri = curso.videoUri
            if (uri != null) {
                OutlinedButton(onClick = { mostrarVideo = !mostrarVideo }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(
                            if (mostrarVideo) R.string.admin_ocultar_video else R.string.admin_ver_video
                        )
                    )
                }
                if (mostrarVideo) {
                    Spacer(modifier = Modifier.height(8.dp))
                    VideoPlayer(uri = uri, modifier = Modifier.fillMaxWidth())
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAprobar, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.admin_aprobar))
                }
                OutlinedButton(onClick = onRechazar, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.admin_rechazar), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}