package com.example.chumm.features.feed.ui.feed_screen

import android.net.Uri
import android.util.Log
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.chumm.R
import com.example.chumm.core.ui.animation.ultraSensitiveHorizontalPagerPriority
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.data.DTO.GetPostsItem
import com.example.chumm.features.feed.ui.feed_screen.components.VideoPlayerPreView
import com.google.gson.Gson
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun FeedMedia(
    postId:Int,
    mediaList:List<GetPostsItem>,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    navController: NavController,
    sharedViewModel: FeedViewModel,
    isPostVisible: Boolean
) {

    val initialPage by sharedViewModel.pagerIndexMap.collectAsState()
    val savedIndex = initialPage[postId] ?: 0


    Log.d("PAGER_DEBUG", "ItemImage PostID=$postId composed, savedIndex=$savedIndex, isVisible=$isPostVisible")


    val pagerState = rememberPagerState(
        initialPage = savedIndex,
        pageCount = { mediaList.size },
    )

    LaunchedEffect(pagerState.isScrollInProgress) {
        Log.d("PAGER_DEBUG", "PostID=$postId pager isScrolling=${pagerState.isScrollInProgress}, currentPage=${pagerState.currentPage}")
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            Triple(
                isPostVisible,
                pagerState.currentPage,
                pagerState.isScrollInProgress
            )
        }
            .distinctUntilChanged()
            .collect { (visible, page, scrolling) ->

                if (visible && !scrolling) {
                    Log.d("PAGER_DEBUG", "PostID=$postId saving page=$page")
                    sharedViewModel.saveVideoState(postId, page)
                } else {
                    Log.d("PAGER_DEBUG", "PostID=$postId skip save: visible=$visible, scrolling=$scrolling")
                }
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
    ) {
        HorizontalPager(
            modifier = Modifier
                .ultraSensitiveHorizontalPagerPriority(),
            state = pagerState,
            key = { index -> "${postId}_page_$index"}
        ) { index ->
            val media = mediaList[index]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentHeight()
                    .aspectRatio(4f / 5f)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        sharedViewModel.saveVideoState(postId, pagerState.currentPage)
                        val encodedList = Uri.encode(Gson().toJson(mediaList))
                        navController.navigate("FeedDetailScreen/$postId/$encodedList/${pagerState.currentPage}")
                    },
                contentAlignment = Alignment.Center
            ) {
                when (media.type.lowercase()) {
                    "image" -> {
                        with(sharedTransitionScope) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(media.url)
                                    .crossfade(false)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .build(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharedElement(
                                        state = rememberSharedContentState(key = "media/${media.id}"),
                                        animatedVisibilityScope = animatedContentScope,
                                        boundsTransform = { _, _ ->
//                                        spring(
//                                            dampingRatio = 0.8f,
//                                            stiffness = 1380f
//                                        )
                                            tween(
                                                durationMillis = 350,
                                                easing = FastOutSlowInEasing
                                            )
                                        },
//                                        clipInOverlayDuringTransition = OverlayClip(
//                                            clipShape = RoundedCornerShape(10.dp)
//                                        )
                                    ),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    "video" -> {
                        with(sharedTransitionScope) {
                            val isVisible = isPostVisible && pagerState.settledPage == index
                            VideoPlayerPreView(
                                url = media.url,
                                postId = postId,
                                mediaIndex = index,
                                isActive = isVisible,
                                viewModel = sharedViewModel,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharedElement(
                                        state = rememberSharedContentState(key = "media/${media.id}"),
                                        animatedVisibilityScope = animatedContentScope,
                                        boundsTransform = { _, _ ->
                                            spring(
                                                dampingRatio = 0.8f,
                                                stiffness = 1380f
                                            )
                                        },
//                                        clipInOverlayDuringTransition = OverlayClip(
//                                            clipShape = RoundedCornerShape(10.dp)
//                                        ),
                                    )
                            )
                        }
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
                        top = 20.dp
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
                    .padding(bottom = 10.dp),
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
    }
}