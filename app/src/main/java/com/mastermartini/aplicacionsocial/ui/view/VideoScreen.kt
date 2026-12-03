package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mastermartini.aplicacionsocial.ui.components.VideoPlayer

@Composable
fun VideoScreen(
    navController: NavHostController,
    cursoId: Int,
    videoUri: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (!videoUri.isNullOrBlank()) {
            VideoPlayer(
                uri = videoUri,
                autoPlay = true,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = "Video no disponible",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
