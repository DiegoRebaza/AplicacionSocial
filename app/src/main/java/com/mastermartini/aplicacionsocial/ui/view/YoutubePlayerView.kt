package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@Composable
fun ReproductorYouTube(
    urlOId: String,
    autoPlay: Boolean = false,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val videoId = remember(urlOId) { extraerIdYouTube(urlOId) ?: urlOId }
    var playerInstance by remember { mutableStateOf<YouTubePlayer?>(null) }

    // Si cambia el videoId mientras el reproductor ya está en pantalla, carga el nuevo video
    LaunchedEffect(videoId, playerInstance) {
        playerInstance?.let { player ->
            if (autoPlay) player.loadVideo(videoId, 0f)
            else player.cueVideo(videoId, 0f)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            YouTubePlayerView(context).apply {
                lifecycleOwner.lifecycle.addObserver(this)
                addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        playerInstance = youTubePlayer
                        if (autoPlay) youTubePlayer.loadVideo(videoId, 0f)
                        else youTubePlayer.cueVideo(videoId, 0f)
                    }
                })
            }
        },
        onRelease = { view ->
            lifecycleOwner.lifecycle.removeObserver(view)
            view.release()
        }
    )
}

fun extraerIdYouTube(url: String): String? {
    val regex = Regex("(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/)|youtu\\.be/)([a-zA-Z0-9_-]{11})")
    return regex.find(url)?.groupValues?.get(1)
}
