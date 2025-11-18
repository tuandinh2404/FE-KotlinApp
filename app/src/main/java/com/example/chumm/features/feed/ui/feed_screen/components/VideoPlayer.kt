package com.example.chumm.features.feed.ui.feed_screen.components

import android.content.Context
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
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.chumm.features.feed.FeedViewModel
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner


class SimplePlayerView(context: Context): PlayerView(context) {
    init {
        useController = false
    }

    override fun setControllerVisibilityListener(listener: ControllerVisibilityListener?) {
    }
}


@Composable
fun VideoPlayerPreView(
    url:String,
    postId: Int,
    mediaIndex: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel
    ) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val exoPlayer = remember(url) { viewModel.getOrCreatePlayer(context, url) }


    var thumbnail by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingThumbnail by remember { mutableStateOf(true) }


    LaunchedEffect(url) {
        thumbnail = viewModel.getThumbnail(url)
        isLoadingThumbnail = false
    }


    var isPlayerReady by remember { mutableStateOf(false) }
    var shouldPlayWhenReady by remember { mutableStateOf(false) }


    DisposableEffect(exoPlayer) {
        val lister = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isPlayerReady = playbackState == Player.STATE_READY
            }
        }
        exoPlayer.addListener(lister)
        onDispose { exoPlayer.removeListener(lister) }
    }

    var isPlayerAlive by remember { mutableStateOf(true) }

    LaunchedEffect(isActive, exoPlayer) {
        Log.d("VideoPlayer", "PostID=$postId, Index=$mediaIndex, isActive=$isActive")

        if(!isPlayerAlive) return@LaunchedEffect
        try {
            if (isActive && isPlayerReady) {
                viewModel.pauseAllPlayer()

                val lastposition = viewModel.playBackPositions[url] ?: 0L
                if(lastposition > 0 && !exoPlayer.isPlaying) {
                    exoPlayer.seekTo(lastposition)
                }
                if(!exoPlayer.isPlaying) {
                    exoPlayer.play()
                }
            } else {
                if (exoPlayer.isPlaying) {
                    val currentPos = exoPlayer.currentPosition
                    viewModel.savePlayBackPosition(url, currentPos)
                    exoPlayer.pause()
                }
            }
        } catch (e: IllegalStateException) {
            Log.d("VideoPlayer", "Error: ${e.message}")
            isPlayerAlive = false
        }
    }

    LaunchedEffect(isActive, exoPlayer) {
        if (isActive && isPlayerAlive) {
            try {
                while (isActive) {
                    delay(1000)
                    if (exoPlayer.isPlaying && isPlayerAlive) {
                        viewModel.savePlayBackPosition(url, exoPlayer.currentPosition)
                    }
                }
            } catch (e: Exception) {
                isPlayerAlive = false
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when(event) {
                Lifecycle.Event.ON_PAUSE -> {
                    shouldPlayWhenReady = exoPlayer.isPlaying
                    if(exoPlayer.isPlaying) {
                        viewModel.savePlayBackPosition(url, exoPlayer.currentPosition)
                        exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    val lastPosition = viewModel.playBackPositions[url] ?: 0L
                    if(lastPosition > 0) {
                        exoPlayer.seekTo(lastPosition)
                    }
                    if(isActive && shouldPlayWhenReady) {
                        exoPlayer.play()
                    }
                }
                Lifecycle.Event.ON_DESTROY -> {
                    viewModel.releaseAllPlayers()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


    AndroidView(
        factory = { ctx ->
            SimplePlayerView(ctx).apply {
                player = exoPlayer

                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM

                isClickable = false
                isFocusable = false
                isFocusableInTouchMode = false
            }
        },
        update = { view ->
            if (view.player != exoPlayer) {
                view.player = exoPlayer
            }
        },
        modifier = modifier


    )

}