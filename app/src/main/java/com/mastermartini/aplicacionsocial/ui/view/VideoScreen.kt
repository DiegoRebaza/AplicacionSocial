package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mastermartini.aplicacionsocial.R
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
                text = stringResource(R.string.video_no_disponible),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}