package com.mastermartini.aplicacionsocial.ui.components

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.mastermartini.aplicacionsocial.ui.view.ReproductorYouTube

// Campo de texto con mensaje de error, se ahorra codigo en login y registro
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error, color = MaterialTheme.colorScheme.error) }
        } else null,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        modifier = modifier.fillMaxWidth()
    )
}

// Reproductor 16:9 de YouTube. Lo usan la pantalla de video, la preview al subir y la revisión del administrador.
@Composable
fun VideoPlayer(
    uri: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false
) {
    ReproductorYouTube(
        urlOId = uri,
        autoPlay = autoPlay,
        modifier = modifier.aspectRatio(16f / 9f)
    )
}
