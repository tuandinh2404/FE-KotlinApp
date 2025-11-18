package com.example.chumm.features.feed.ui

import android.app.Activity
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.media3.ui.PlayerView
import com.example.chumm.R
import com.example.chumm.features.feed.data.DTO.GetPostsItem
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.sqrt
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import coil.request.ImageRequest
import com.example.chumm.features.feed.FeedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun isKeyboardOpen(): Boolean {
    return WindowInsets.isImeVisible
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api:: class)
@Composable
fun FeedDetailScreen(
    navController: NavController,
    postId: Int,
    mediaList: List<GetPostsItem>,
    startIndex: Int,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    onBack: () -> Unit,
    sharedViewModel: FeedViewModel



) {
    val context = LocalContext.current
    val currentIndex by sharedViewModel.pagerIndexMap.collectAsState()
    val savedIndex = currentIndex[postId] ?: 0

    val pagerState = rememberPagerState(
        initialPage = savedIndex,
        pageCount = { mediaList.size })
    val view = LocalView.current

    val getFeed by sharedViewModel.getFeed.collectAsState()
    var showOvarLay by remember { mutableStateOf(true) }
    var scale by remember { mutableStateOf(1f) }
    val offsetX = remember { Animatable(0f) }
    var offsetY = remember { Animatable(0f) }
    var isDay = LocalTime.now().hour in 6..17




    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isOpenBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }

    val window = (view.context as? Activity)?.window

    val controller = WindowCompat.getInsetsController(window, view)

    DisposableEffect(Unit) {
        if (window != null) {
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()

            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = false
        }
        onDispose {
            if (window != null) {

                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                if (isDay) {
                    controller.isAppearanceLightStatusBars = true
                    controller.isAppearanceLightNavigationBars = true
                } else {
                    controller.isAppearanceLightStatusBars = false
                    controller.isAppearanceLightNavigationBars = false
                }
            }
        }
    }



    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
            Log.d("DetailScreen", "Saving PostID=$postId, Index=$page")
                sharedViewModel.saveVideoState(postId, page)
        }
    }

    LaunchedEffect(pagerState.currentPage, mediaList.size) {
        if (mediaList.size > 1) {
            val nextIndex = (pagerState.currentPage + 1) % mediaList.size
            val nextMedia = mediaList.getOrNull(nextIndex)
            if (nextMedia?.type?.lowercase() == "video") {
                sharedViewModel.getThumbnail(nextMedia.url)
            }
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        isOpenBottomSheet = true
                    }
                ) {
                    showOvarLay = !showOvarLay
                }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)

                        if (scale > 1.1f) {
                            val maxOffsetX = 300f
                            val maxOffsetY = 500f
                            launch {
                                offsetX.snapTo(
                                    (offsetX.value + pan.x).coerceIn(
                                        -maxOffsetX,
                                        maxOffsetX
                                    )
                                )
                            }
                            launch {
                                offsetY.snapTo(
                                    (offsetY.value + pan.y).coerceIn(
                                        -maxOffsetY,
                                        maxOffsetY
                                    )
                                )
                            }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    detectDragGestures(
                        onDragEnd = {
                            if (scale <= 1.1f) {
                                val distance =
                                    sqrt(offsetX.value * offsetX.value + offsetY.value * offsetY.value)
                                if (distance > 100f) {
                                    sharedViewModel.saveVideoState(postId, pagerState.currentPage)
                                    onBack()
                                } else {
                                    launch {
                                        offsetX.animateTo(
                                            0f,
                                            spring(dampingRatio = 1f, stiffness = 500f)
                                        )
                                    }
                                    launch {
                                        offsetY.animateTo(
                                            0f,
                                            spring(dampingRatio = 1f, stiffness = 500f)
                                        )
                                    }
                                }
                            }
                        }
                    ) { change, dragAmount ->
                        if (scale <= 1.1f) {
                            change.consume()
                            launch {
                                offsetX.snapTo(
                                    (offsetX.value + dragAmount.x).coerceIn(
                                        -500f,
                                        500f
                                    )
                                )
                            }
                            launch {
                                offsetY.snapTo(
                                    (offsetY.value + dragAmount.y).coerceIn(
                                        -800f,
                                        800f
                                    )
                                )
                            }
                        }
                    }

                }
            }
            .background(Color.Black),
        contentAlignment = Alignment.Center


    ) {
        if(isOpenBottomSheet) {
            ModalBottomSheet(
                sheetState = sheetState,
                containerColor = Color.White,
                onDismissRequest = {
                    isOpenBottomSheet = false
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(

                    ) {
                        Text(
                            text = "Tai anh"
                        )
                    }
                }
            }
        }
        if (mediaList.size > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        end = 20.dp,
                        top = 90.dp
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .width(50.dp)
                        .height(30.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center

                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${mediaList.size}",
                        color = Color.White,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        )
                }
            }
        }
        if(mediaList.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
                    .zIndex(1f)
                ,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(mediaList.size) { index ->
                    val isSelected = pagerState.currentPage == index

                    val size by animateDpAsState(
                        targetValue = if(isSelected) 10.dp else 8.dp,
                        animationSpec = tween(durationMillis = 300)
                    )
                    val color by animateColorAsState(
                        targetValue = if(isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                        animationSpec = tween(durationMillis = 300)
                    )
                    Box(
                        modifier = Modifier
                            .size(size)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) { page ->
            val media = mediaList[page]
            when (media.type.lowercase()) {
                "image" -> {
                    with(sharedTransitionScope) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(media.url)
                                .crossfade(false)
                                .build(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .sharedElement(
                                    state = rememberSharedContentState(key = "media/${media.id}"),
                                    animatedVisibilityScope = animatedContentScope,
                                    boundsTransform = { _, _ ->
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    },
                                )
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX.value,
                                    translationY = offsetY.value
                                ),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }

                "video" -> {
                    with(sharedTransitionScope) {
                        val shouldPlay = pagerState.settledPage  == page
                        VideoPlayerFullScreen(
                            url = media.url,
                            postId = postId,
                            mediaIndex = page,
                            isActive = shouldPlay,
                            scale = scale,
                            offsetX = offsetX.value,
                            offsetY = offsetY.value,
                            viewModel = sharedViewModel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .sharedElement(
                                    state = rememberSharedContentState(key = "media/${media.id}"),
                                    animatedVisibilityScope = animatedContentScope,
                                    boundsTransform = { _, _ ->
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    },
                                )
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showOvarLay,
            enter = fadeIn(),
            exit = fadeOut(),

            ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 30.dp)
                        .align(Alignment.TopCenter)

                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                sharedViewModel.saveVideoState(postId, pagerState.currentPage)
                                onBack()
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.close),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(30.dp),
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { isOpenBottomSheet = true }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.more),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(30.dp),
                                tint = Color.White
                            )
                        }

                    }

                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .padding(bottom = 70.dp)
                        .align(Alignment.BottomCenter)

                ) {

                }
            }

        }


    }
}

@Composable
fun VideoPlayerFullScreen(
    url: String,
    postId: Int,
    mediaIndex: Int,
    isActive: Boolean,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    viewModel: FeedViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val exoPlayer = remember(url) {
        viewModel.getOrCreatePlayer(context, url)
    }

    var thumbnail by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingThumbnail by remember { mutableStateOf(true) }
    var isPlayerReady by remember { mutableStateOf(false) }
    var isPlayerAlive by remember { mutableStateOf(true) }

    LaunchedEffect(url) {
        thumbnail = viewModel.getThumbnail(url)
        isLoadingThumbnail = false
    }

    DisposableEffect(exoPlayer) {
        val lister = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isPlayerReady = playbackState == Player.STATE_READY
            }
        }
        exoPlayer.addListener(lister)
        onDispose { exoPlayer.removeListener(lister) }
    }

    LaunchedEffect(isActive, exoPlayer) {
        Log.d("VideoPlayer", "PostID=$postId, Index=$mediaIndex, isActive=$isActive")
        try {
            if (isActive && isPlayerAlive) {
                viewModel.pauseAllPlayer()
                if(exoPlayer.playbackState != Player.STATE_IDLE || exoPlayer.playWhenReady != null) {
                    exoPlayer.play()
                }
            } else {
                if(isPlayerAlive) {
                    viewModel.savePlayBackPosition(url, exoPlayer.currentPosition)
                    exoPlayer.pause()
                }
            }
        } catch(e: IllegalStateException) {
            Log.d("VideoPlayer", "Error: ${e.message}")
            isPlayerAlive = false
        }
    }

    LaunchedEffect(isActive, exoPlayer) {
        if(isActive && isPlayerAlive) {
            try {
                while (true) {
                    delay(1000)
                    if (exoPlayer.isPlaying && isPlayerAlive) {
                        viewModel.savePlayBackPosition(url, exoPlayer.currentPosition)
                    }
                }
            } catch(e: Exception) {
                isPlayerAlive = false
            }
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
            }
        },
        update = { view ->
            if (view.player != exoPlayer) {
                view.player = exoPlayer
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offsetX,
                translationY = offsetY
            )
    )



}
