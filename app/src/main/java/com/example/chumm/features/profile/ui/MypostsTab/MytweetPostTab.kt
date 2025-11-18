package com.example.chumm.features.profile.ui.MypostsTab

import android.net.Uri
import android.util.Log
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.chumm.R
import com.example.chumm.core.utils.FormatTimeAgo
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.features.profile.ui.components.PlayerVideo
import com.example.chumm.features.tweet.data.TweetPost
import com.google.gson.Gson
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalTime

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SharedTransitionScope.MyTweetPostTab(
    navController: NavController,
    postId: Int,
    uid: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    sharedIndexMyPostTabViewModel: ProfileViewModel
) {
    val myTweet by sharedIndexMyPostTabViewModel.myTweetPost.collectAsState()
    val forcusManager = LocalFocusManager.current


    val stateSheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isShowBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }
    val isDay = LocalTime.now().hour in 6..17
    val listState = rememberLazyListState()
    var comment by remember { mutableStateOf("") }
    var commentValid by remember { mutableStateOf(false) }

    LaunchedEffect(postId) {
        sharedIndexMyPostTabViewModel.getTweet(postId)
    }

    val dayColor = if (isDay) Color.White else Color.Black




    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                forcusManager.clearFocus()
            }
            .padding(
                WindowInsets.statusBars
                    .add(WindowInsets.navigationBars)
                    .asPaddingValues()
            )
            .background(dayColor),
    ) {
        if (isShowBottomSheet) {
            ModalBottomSheet(
                sheetState = stateSheet,
                onDismissRequest = {
                    isShowBottomSheet = false
                },
                containerColor = if (isDay) Color(0xFFF5F5F5) else Color(0xFF262626),
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {

            }
        }
        Scaffold(
            bottomBar = {
                CommentInputBar(
                    comment = comment,
                    onCommentChange = {
                        comment = it
                    },
                    onCommentValid = {
                        commentValid = it
                    },

                    )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),

            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                    ,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        painter = painterResource(R.drawable.left_back),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .padding(start = 10.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                navController.navigateUp()
                            }
                    )
                    Icon(
                        painter = painterResource(R.drawable.more),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                isShowBottomSheet = true
                            }
                            .padding(end = 10.dp)
                    )
                }
                myTweet?.let { item ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(dayColor),
                        state = listState,
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        bottom = 3.dp
                                    )
                                    .background(dayColor)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .background(
                                            dayColor,
                                            RoundedCornerShape(3.dp)
                                        )

                                ) {
                                    ProfileName(
                                        uid = uid,
                                        avatar = item.profileimage,
                                        createAt = item.createat,
                                        navController = navController,
                                    )

                                    ItemContext(
                                        context = item.context
                                    )

                                    ItemImage(
                                        postId = item.post_id,
                                        mediaList = item.media,
                                        navController = navController,
                                        sharedTransitionScope = sharedTransitionScope,
                                        animatedContentScope = animatedContentScope,
                                        sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
                                    )


                                }

                            }

                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun CommentInputBar(
    comment: String,
    onCommentChange: (String) -> Unit,
    onCommentValid: (Boolean) -> Unit

) {
    val isDay = LocalTime.now().hour in 6..17
    val itemColor = if(isDay) Color.Black else Color.White
    val itemContainer = if(isDay) Color(0xFFDEDEDE) else Color(0xFF3f3f3f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
        ,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .animateContentSize()
            ,
            contentAlignment = Alignment.Center
        ) {
            TextField(
                value = comment,
                onValueChange = {
                    onCommentChange(it)
                },
                modifier = Modifier
                    .fillMaxWidth(0.85f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = itemContainer,
                    unfocusedContainerColor = itemContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = itemColor
                ),
                shape = RoundedCornerShape(15.dp)

            )
        }

    }
}


@Composable
private fun ProfileName(
    uid: String,
    avatar: String?,
    createAt: String,
    navController: NavController,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
        ,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(25.dp))
                .background(Color.Black)
        ) {
            AsyncImage(
                model = avatar,
                contentDescription = null,
                modifier = Modifier
                    .size(50.dp)
            )
        }
        Column(
            modifier = Modifier
                .padding(start = 8.dp)

        ) {
            Text(
                text = uid
            )
            Text(
                text = FormatTimeAgo(createAt),
                color = Color.Gray,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight(800),
                fontFamily = FontFamily.Default
            )
        }
    }
}


@OptIn(ExperimentalSharedTransitionApi::class)

@Composable
private fun SharedTransitionScope.ItemImage(
    mediaList: List<TweetPost>,
    postId: Int,
    navController: NavController,
    sharedIndexMyPostTabViewModel: ProfileViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
) {
    val currentIndex by sharedIndexMyPostTabViewModel.pagerIndexMap.collectAsState()
    val savedIndex = currentIndex[postId] ?: 0

    val pagerState = rememberPagerState(
        initialPage = savedIndex,
        pageCount = { mediaList.size }
    )


    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged() // Chỉ update khi thay đổi
            .collect { page ->
                Log.d("TweetScreen", "Updating PostID=$postId to Page=$page")
                sharedIndexMyPostTabViewModel.saveVideoState(postId, page)
            }
    }




    Box(
    ) {
        HorizontalPager(
            state = pagerState,
        ) { index ->
            val media = mediaList[index]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentHeight()
                    .aspectRatio(4f / 5f)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        sharedIndexMyPostTabViewModel.saveVideoState(postId, pagerState.currentPage)
                        val encodedList = Uri.encode(Gson().toJson(mediaList))
                        navController.navigate("FeedDetailScreen/$postId/$encodedList/${pagerState.currentPage}")
                    },
                contentAlignment = Alignment.Center
            ) {
                when (media.type.lowercase()) {
                    "image" -> {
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
                                    state = rememberSharedContentState(key = "mediaMyPost/${media.id}"),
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
                                    clipInOverlayDuringTransition = OverlayClip(
                                        clipShape = RoundedCornerShape(10.dp)
                                    )
                                ),
                            contentScale = ContentScale.Crop
                        )
                    }

                    "video" -> {
                        val isVisible = pagerState.currentPage == index
                        PlayerVideo(
                            url = media.url,
                            postId = postId,
                            mediaIndex = index,
                            isActive = isVisible,
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedElement(
                                    state = rememberSharedContentState(key = "mediaMyPost/${media.id}"),
                                    animatedVisibilityScope = animatedContentScope,
                                    boundsTransform = { _, _ ->
                                        spring(
                                            dampingRatio = 0.8f,
                                            stiffness = 1380f
                                        )
                                    },
                                    clipInOverlayDuringTransition = OverlayClip(
                                        clipShape = RoundedCornerShape(10.dp)
                                    )
                                )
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
                        color = Color.White
                    )
                }
            }
        }
        if (mediaList.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(mediaList.size) { index ->
                    val isSelected = pagerState.currentPage == index

                    val size by animateDpAsState(
                        targetValue = if (isSelected) 10.dp else 8.dp,
                        animationSpec = tween(durationMillis = 300)
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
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

@Composable
private fun ItemContext(
    context: String
) {
    val isDay = LocalTime.now().hour in 6..17

    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Text(
            text = context,
            fontSize = 25.sp,
            color = if (isDay) Color.Black else Color.White,
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
        )

    }
}
