package com.example.chumm.features.tweet.ui.tweet_post_screen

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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.chumm.features.tweet.TweetViewModel
import com.example.chumm.R
import com.example.chumm.core.utils.FormatTimeAgo
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.ui.feed_screen.components.VideoPlayerPreView
import com.example.chumm.features.tweet.data.TweetPost
import com.google.gson.Gson
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalTime

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TweetPostScreen(
    navController: NavController,
    postId: Int,
    uid: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    viewModel: TweetViewModel = hiltViewModel(),
    sharedViewModel: FeedViewModel
) {
    val tweet by viewModel.tweetPost.collectAsState()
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
        viewModel.getTweet(postId)
    }

    val dayColor = if (isDay) Color.White else Color.Black
    val itemColor = if(isDay) Color.Black else Color.White




    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                forcusManager.clearFocus()
            }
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                )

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

            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(dayColor)
            ) {
                TopAppBar(
                    title = {
                    },
                    navigationIcon = {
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
                                },
                            tint = itemColor
                        )
                    },
                    actions = {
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
                                .padding(end = 10.dp),
                            tint = itemColor
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Red
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(85.dp)
                )
                tweet?.let { item ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                        ,
                        state = listState,
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()

                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .background(
                                            dayColor,
                                            RoundedCornerShape(3.dp)
                                        )

                                ) {
                                    ItemUser(
                                        uid = uid,
                                        avatar = item.profileimage,
                                        createAt = item.createat,
                                        navController = navController,
                                        viewModel = viewModel,
                                        itemColor = itemColor
                                    )

                                    if(item.context.isNotEmpty()) {
                                        ItemContext(
                                            context = item.context
                                        )
                                    } else {
                                        Box(
                                            Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                        )
                                    }
                                    TweetMedia(
                                        postId = item.post_id,
                                        mediaList = item.media,
                                        navController = navController,
                                        sharedTransitionScope = sharedTransitionScope,
                                        animatedContentScope = animatedContentScope,
                                        sharedViewModel = sharedViewModel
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
private fun ItemContext(
    context: String
) {
    val isDay = LocalTime.now().hour in 6..17

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 7.dp)
    ) {
        Text(
            text = context,
            fontSize = 25.sp,
            color = if (isDay) Color.Black else Color.White,
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
        )

    }
}