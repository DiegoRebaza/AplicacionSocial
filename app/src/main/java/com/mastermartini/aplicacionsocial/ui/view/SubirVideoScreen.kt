package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.model.Categoria
import com.mastermartini.aplicacionsocial.ui.components.VideoPlayer
import com.mastermartini.aplicacionsocial.ui.components.categoriaTexto
import com.mastermartini.aplicacionsocial.ui.components.texto
import com.mastermartini.aplicacionsocial.util.Mensaje
import com.mastermartini.aplicacionsocial.util.Validadores
import com.mastermartini.aplicacionsocial.util.extraerIdYouTube
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun SubirVideoScreen(viewModel: AuthViewModel) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf(Categoria.seleccionables.first()) }
    var urlYoutube by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<Mensaje?>(null) }
    // Los errores de título y descripción solo se muestran tras intentar publicar
    var intentoPublicar by remember { mutableStateOf(false) }

    val youtubeId = remember(urlYoutube) { extraerIdYouTube(urlYoutube.trim()) }

    val errorTitulo = if (intentoPublicar) Validadores.tituloVideo(titulo) else null
    val errorDescripcion = if (intentoPublicar) Validadores.descripcionVideo(descripcion) else null
    // El enlace se valida mientras escribe, pero no marca error si está vacío
    val errorEnlace = when {
        urlYoutube.isNotBlank() -> Validadores.enlaceYouTube(urlYoutube)
        intentoPublicar -> Validadores.enlaceYouTube(urlYoutube)
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.subir_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        SelectorCategoria(
            seleccionada = categoria,
            onSeleccionar = { categoria = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoVideo(
            value = titulo,
            onValueChange = { titulo = it },
            label = stringResource(R.string.campo_titulo_video),
            errorRes = errorTitulo
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoVideo(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = stringResource(R.string.campo_descripcion),
            errorRes = errorDescripcion,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoVideo(
            value = urlYoutube,
            onValueChange = { urlYoutube = it },
            label = stringResource(R.string.campo_youtube),
            errorRes = errorEnlace,
            placeholder = stringResource(R.string.youtube_placeholder),
            singleLine = true
        )

        // Vista previa en vivo cuando se pega un enlace válido
        youtubeId?.let { id ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                stringResource(R.string.subir_vista_previa),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            VideoPlayer(uri = id, modifier = Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                intentoPublicar = true
                if (Validadores.videoValido(titulo, descripcion, urlYoutube)) {
                    viewModel.agregarNuevoCurso(titulo, descripcion, categoria, urlYoutube.trim()) { exito, texto ->
                        mensaje = texto
                        if (exito) {
                            titulo = ""
                            descripcion = ""
                            urlYoutube = ""
                            intentoPublicar = false
                        }
                    }
                } else {
                    mensaje = Mensaje.Res(R.string.subir_error_campos)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(stringResource(R.string.subir_publicar))
        }

        mensaje?.let {
            Text(it.texto(), modifier = Modifier.padding(top = 16.dp), color = MaterialTheme.colorScheme.primary)
        }

        MisVideos(viewModel)
    }
}

@Composable
private fun CampoVideo(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errorRes: Int?,
    placeholder: String? = null,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        isError = errorRes != null,
        supportingText = errorRes?.let {
            { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else maxLines,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ColumnScope.MisVideos(viewModel: AuthViewModel) {
    val misVideos = viewModel.misVideos
    if (misVideos.isEmpty()) return

    Spacer(modifier = Modifier.height(24.dp))
    Text(
        stringResource(R.string.subir_mis_videos),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.align(Alignment.Start)
    )
    Spacer(modifier = Modifier.height(8.dp))
    misVideos.forEach { curso ->
        Text(
            text = "• ${curso.titulo} — ${curso.estado.texto()}",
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
            Text(stringResource(R.string.subir_categoria, seleccionada.categoriaTexto()))
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            Categoria.seleccionables.forEach { categoria ->
                DropdownMenuItem(
                    text = { Text(categoria.categoriaTexto()) },
                    onClick = {
                        onSeleccionar(categoria)
                        expandido = false
                    }
                )
            }
        }
    }
}