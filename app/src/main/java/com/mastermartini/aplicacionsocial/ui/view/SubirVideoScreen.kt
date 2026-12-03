package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mastermartini.aplicacionsocial.model.Categoria
import com.mastermartini.aplicacionsocial.ui.components.VideoPlayer
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun SubirVideoScreen(viewModel: AuthViewModel) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf(Categoria.seleccionables.first()) }
    var urlYoutube by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    // Extrae el ID solo si la URL ingresada tiene un formato válido de YouTube
    val youtubeIdValido = remember(urlYoutube) { extraerIdYouTube(urlYoutube.trim()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Subir Nuevo Video",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        SelectorCategoria(
            seleccionada = categoria,
            onSeleccionar = { categoria = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del video") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = urlYoutube,
            onValueChange = { urlYoutube = it },
            label = { Text("Enlace de YouTube") },
            placeholder = { Text("https://youtu.be... o ://youtube.com...") },
            isError = urlYoutube.isNotBlank() && youtubeIdValido == null,
            supportingText = if (urlYoutube.isNotBlank() && youtubeIdValido == null) {
                { Text("Ingresa un enlace válido de YouTube", color = MaterialTheme.colorScheme.error) }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Preview en vivo cuando se pega un enlace válido de YouTube
        youtubeIdValido?.let { id ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Vista previa",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            VideoPlayer(uri = id, modifier = Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (titulo.isNotBlank() && descripcion.isNotBlank() && youtubeIdValido != null) {
                    viewModel.agregarNuevoCurso(titulo, descripcion, categoria, urlYoutube.trim())
                    mensaje = if (viewModel.esAdmin) {
                        "¡Video publicado con éxito!"
                    } else {
                        "¡Video enviado! Será visible cuando un administrador lo apruebe."
                    }
                    titulo = ""
                    descripcion = ""
                    urlYoutube = ""
                } else {
                    mensaje = "Completa todos los campos con un enlace válido de YouTube."
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Publicar Video")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje, modifier = Modifier.padding(top = 16.dp), color = MaterialTheme.colorScheme.primary)
        }

        MisVideos(viewModel)
    }
}

// Lista los videos subidos por el usuario con su estado de revisión
@Composable
private fun ColumnScope.MisVideos(viewModel: AuthViewModel) {
    val misVideos = viewModel.misVideos
    if (misVideos.isEmpty()) return

    Spacer(modifier = Modifier.height(24.dp))
    Text("Mis videos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
    Spacer(modifier = Modifier.height(8.dp))
    misVideos.forEach { curso ->
        Text(
            text = "• ${curso.titulo} — ${curso.estado.etiqueta}",
            color = Color.Gray,
            modifier = Modifier.align(Alignment.Start).padding(vertical = 2.dp)
        )
    }
}

@Composable
private fun SelectorCategoria(
    seleccionada: String,
    onSeleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Categoría: $seleccionada")
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            Categoria.seleccionables.forEach { categoria ->
                DropdownMenuItem(
                    text = { Text(categoria) },
                    onClick = {
                        onSeleccionar(categoria)
                        expandido = false
                    }
                )
            }
        }
    }
}
