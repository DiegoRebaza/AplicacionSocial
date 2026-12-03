package com.mastermartini.aplicacionsocial.ui.view

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun PerfilScreen(navController: NavController, viewModel: AuthViewModel) {
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
        foto?.let(viewModel::onFotoCambiada)
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) cameraLauncher.launch(null)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mi Perfil", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))

        FotoPerfil(viewModel.fotoPerfil)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = viewModel.usuarioLogueado, style = MaterialTheme.typography.titleLarge)
        Text(text = viewModel.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tomar / Editar Foto")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Historial de Videos Vistos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.historialVideos.isEmpty()) {
            Text("Aún no has visto ningún video.", color = Color.Gray, modifier = Modifier.align(Alignment.Start))
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(viewModel.historialVideos) { video ->
                    Text("• $video", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                viewModel.cerrarSesion()
                navController.navigate(Rutas.LOGIN) { popUpTo(0) }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar Sesión de ${viewModel.usuarioLogueado}", color = MaterialTheme.colorScheme.error)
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
                contentDescription = "Foto",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text("Sin Foto", color = Color.DarkGray)
        }
    }
}
