package com.example.chumm.features.profile.ui.components

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.chumm.features.feed.FeedViewModel
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue



@Composable
fun PlayerVideo(
    url:String,
    postId: Int,
    mediaIndex: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val exoPlayer = remember(url) { viewModel.getOrCreatePlayer(context, url)}


    var thumbnail by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingThumbnail by remember { mutableStateOf(true) }

    LaunchedEffect(url) {
        thumbnail = viewModel.getThumbnail(url)
        isLoadingThumbnail = false
    }

    var isPlayerReady by remember { mutableStateOf(false) }

    DisposableEffect(exoPlayer) {
        val lister = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isPlayerReady = playbackState == Player.STATE_READY
            }
        }
        exoPlayer.addListener(lister)
        onDispose { exoPlayer.removeListener(lister) }
    }

    LaunchedEffect(isActive) {
        Log.d("VideoPlayer", "PostID=$postId, Index=$mediaIndex, isActive=$isActive")
        if(isActive) {
            viewModel.pauseAllPlayer()
            exoPlayer.play()
        } else {
            viewModel.savePlayBackPosition(url, exoPlayer.currentPosition)
            exoPlayer.pause()
        }
    }

    LaunchedEffect(isActive) {
        if(isActive) {
            while (true) {
                delay(1000)
                if(exoPlayer.isPlaying) {
                    viewModel.savePlayBackPosition(url, exoPlayer.currentPosition)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = exoPlayer
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            }
        },
        modifier = modifier


    )

}
