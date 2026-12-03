package com.mastermartini.aplicacionsocial.ui.view

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.AuthTextField
import com.mastermartini.aplicacionsocial.util.IdiomaManager
import com.mastermartini.aplicacionsocial.util.findActivity
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun PerfilScreen(navController: NavController, viewModel: AuthViewModel) {
    val context = LocalContext.current
    val idiomaActual = IdiomaManager.actual(context)

    // Photo Picker del sistema: no requiere permisos
    val selectorFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(viewModel::onFotoSeleccionada) }

    var nombreEditado by remember(viewModel.usuarioLogueado) { mutableStateOf(viewModel.usuarioLogueado) }
    var passwordNueva by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.limpiarEstadoPerfil() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.perfil_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        FotoPerfil(viewModel.fotoPerfil)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = viewModel.usuarioLogueado, style = MaterialTheme.typography.titleLarge)
        Text(text = viewModel.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                selectorFoto.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.perfil_elegir_foto))
        }

        if (viewModel.errorFoto) {
            Text(
                stringResource(R.string.perfil_foto_error),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        // ----- Idioma -----
        Text(
            stringResource(R.string.idioma_titulo),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.align(Alignment.Start),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = idiomaActual == IdiomaManager.ES,
                onClick = { context.findActivity()?.let { IdiomaManager.cambiar(it, IdiomaManager.ES) } },
                label = { Text(stringResource(R.string.idioma_es)) }
            )
            FilterChip(
                selected = idiomaActual == IdiomaManager.EN,
                onClick = { context.findActivity()?.let { IdiomaManager.cambiar(it, IdiomaManager.EN) } },
                label = { Text(stringResource(R.string.idioma_en)) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        // ----- Editar perfil -----
        Text(
            stringResource(R.string.perfil_editar),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = nombreEditado,
            onValueChange = { nombreEditado = it },
            label = stringResource(R.string.campo_nombre),
            error = viewModel.perfilNombreError
        )
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value = passwordNueva,
            onValueChange = { passwordNueva = it },
            label = stringResource(R.string.campo_password_opcional),
            error = viewModel.perfilPasswordError,
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.actualizarPerfil(nombreEditado, passwordNueva)
                passwordNueva = ""
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.perfil_guardar))
        }

        if (viewModel.perfilExito) {
            Text(
                stringResource(R.string.perfil_actualizado),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        viewModel.perfilError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        // ----- Historial -----
        Text(
            stringResource(R.string.historial_titulo),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.historialVideos.isEmpty()) {
            Text(
                stringResource(R.string.historial_vacio),
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )
        } else {
            viewModel.historialVideos.forEach { video ->
                Text(
                    "• $video",
                    modifier = Modifier.align(Alignment.Start).padding(vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                viewModel.cerrarSesion()
                navController.navigate(Rutas.LOGIN) { popUpTo(0) }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(R.string.cerrar_sesion_de, viewModel.usuarioLogueado),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun FotoPerfil(foto: Bitmap?) {
    Box(
        modifier = Modifier.size(120.dp).clip(CircleShape).background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        if (foto != null) {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = stringResource(R.string.perfil_titulo),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(stringResource(R.string.perfil_sin_foto), color = Color.DarkGray)
        }
    }
}