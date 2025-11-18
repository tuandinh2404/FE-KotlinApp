package com.example.chumm.features.feed.ui.feed_screen

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import com.example.chumm.R
import com.example.chumm.core.ui.BottomSheetShare
import com.example.chumm.core.ui.LoadingPosts
import com.example.chumm.core.ui.animation.customOverScroll
import com.example.chumm.core.ui.animation.rememberScrollLocker
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.data.DTO.GetPostResponse
import com.example.chumm.features.feed.ui.feed_screen.components.ItemAvatarandUser
import com.example.chumm.features.feed.ui.feed_screen.components.NoteStory
import com.example.chumm.features.profile.ProfileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalTime
import kotlin.math.roundToInt

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    navController: NavController,
    feedController : NavController,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    sharedViewModel: FeedViewModel,
    isPostVisible: Boolean = true,
    sharedIndexMyPostTabViewModel: ProfileViewModel
) {
    val activityContext = LocalContext.current as ComponentActivity

    val listState = rememberLazyListState()
    var overScrollOffset by remember { mutableFloatStateOf(0f) }

    var currentVisiblePostId by remember { mutableStateOf<Int?>(null) }

    var previousScrollOffset by remember { mutableStateOf(0) }
    var isScrollingDown by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val fraction by remember {
        derivedStateOf { scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f) }
    }

    val getFeed by sharedViewModel.getFeed.collectAsState()
    val isLoading by sharedViewModel.isLoading.collectAsState()
    val isLoadingMore by sharedViewModel.isLoadingMore.collectAsState()

    val isDay = LocalTime.now().hour in 6..17
    val backroundColor = if(isDay) Color.White else Color.Black
    val itemColor = if(isDay) Color.Black else Color.White

    val scrimColor = Color.Black.copy(alpha = 0.20f)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false )
    var isSheetOpen by rememberSaveable { mutableStateOf<GetPostResponse?>(null) }
    val sheetStateShare = rememberModalBottomSheetState(skipPartiallyExpanded = false )
    var isSheetOpenShare by rememberSaveable { mutableStateOf<GetPostResponse?>(null) }

    val sharedLocker = rememberScrollLocker()

    LaunchedEffect(Unit) {
        sharedViewModel.getFeed()
        sharedIndexMyPostTabViewModel.getUserProfile()
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            Pair(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset
            )
        }
            .collect { (index, offset) ->
                Log.d("SCROLL_DEBUG", "firstVisibleItem=$index, offset=$offset")
            }
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            if (!isPostVisible) {
                Log.d("SCROLL_DEBUG", "Tab NOT visible - returning null")

                null
            } else {
                val visibleItems = listState.layoutInfo.visibleItemsInfo
                Log.d("SCROLL_DEBUG", "Tab visible - visibleItems count=${visibleItems.size}")
                visibleItems
                    .filter { it.key is Int }
                    .maxByOrNull { itemInfo ->
                        val itemTop = itemInfo.offset
                        val itemBottom = itemTop + itemInfo.size
                        val viewpostTop = 0
                        val viewportHeight = listState.layoutInfo.viewportEndOffset

                        val visibleTop = maxOf(itemTop, viewpostTop)
                        val visibleBottom = minOf(itemBottom, viewportHeight)
                        val visibleHeight = maxOf(0, visibleBottom - visibleTop)
                        val itemHeight = itemInfo.size

                        val visibilityRatio = visibleHeight.toFloat() / itemHeight.toFloat()
                        visibilityRatio >= 0.6f

                    }?.key as? Int
            }
        }
            .distinctUntilChanged()
            .collect { postId ->
                if (currentVisiblePostId != postId) {
                    Log.d("SCROLL_DEBUG", "Visible post changed: $currentVisiblePostId -> $postId")
                    currentVisiblePostId = postId
                }
            }
    }

    LaunchedEffect(isPostVisible) {
        Log.d("SCROLL_DEBUG", "===== isPostVisible changed to: $isPostVisible =====")
        if (!isPostVisible) {
            Log.d("FeedScreen", "Tab hidden - pausing all videos")
            sharedViewModel.pauseAllPlayer()
        } else {
            delay(50)
            Log.d("SCROLL_DEBUG", "After delay - firstVisibleItem=${listState.firstVisibleItemIndex}")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sharedViewModel.pauseAllPlayer()
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex != null) {
                    val totalItems = listState.layoutInfo.totalItemsCount

                    if (lastVisibleIndex >= totalItems - 3 && !isLoadingMore) {
                        sharedViewModel.loadMorePosts()
                    }
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .background(backroundColor)
    ) {

        Column(
            Modifier
                .fillMaxSize()
        ) {
            FeedHeader(
                navController = navController,
                scrollBehavior = scrollBehavior,
                isDay = isDay,
                fraction = fraction,
                itemColor = itemColor
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .customOverScroll(
                        listState = listState,
                        onNewOverScrollAmount = { amount ->
                            overScrollOffset = amount
                        }
                    )
                    .offset { IntOffset(0, overScrollOffset.roundToInt()) }
                   ,
                state = listState,
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                item(key = "note_story") {
                    NoteStory(
                        sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel,
                        sharedLocker = sharedLocker
                    )
                }
                items(11) {
                    if(isLoading && getFeed.isEmpty()) {
                        LoadingPosts()
                    }
                }
                items(
                    getFeed,
                    key = { it.post_id },
                    contentType = { "post" }
                ) { item: GetPostResponse ->

                    var listIcon: List<Pair<Painter, String?>> = listOf(
                        painterResource(R.drawable.heart) to "${item.like_count}",
                        painterResource(R.drawable.chatteardroplight) to "2",
                        painterResource(R.drawable.barchart) to "300",
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isDay) Color(0xFFd7d7d7) else Color(0xFF181a22),
                            )

                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    navController.navigate("FeedPostScreen/${item.post_id}/${item.uid}") {
                                        launchSingleTop = true
                                    }
                                }
                                .background(backroundColor, RoundedCornerShape(3.dp))
                                .padding(top = 14.dp)
                        ) {

                            ItemAvatarandUser(
                                item.uid,
                                item.createat,
                                item.profileimage,
                                onMoreClick = { isSheetOpen = item }
                            )

                            FeedContext(
                                context = item.context,
                                itemColor = itemColor
                            )
                            FeedMedia(
                                postId = item.post_id,
                                mediaList = item.media,
                                navController = navController,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedContentScope = animatedContentScope,
                                sharedViewModel = sharedViewModel,
                                isPostVisible = isPostVisible && currentVisiblePostId == item.post_id
                            )


                            FeedActions(
                                sharedViewModel = sharedViewModel,
                                postId = item.post_id,
                                item = item,
                                isSheetOpenShare = { clickedItem ->
                                    isSheetOpenShare = clickedItem
                                }
                            )
                        }
                    }
                }
                if (isLoadingMore) {
                    items(3, key = { "loading_$it"}) {
                        LoadingPosts()
                    }
                }
            }
        }
        if (isSheetOpenShare != null) {
            BottomSheetShare(
                sheetStateShare,
                onDismiss = { isSheetOpenShare = null },
                scrimColor,
                isDay
            )
        }
        if (isSheetOpen != null) {
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = {
                    isSheetOpen = null
                },
                containerColor = if (isDay) Color(0xFFF5F5F5) else Color(0xFF262626),
                scrimColor = scrimColor,
                windowInsets = WindowInsets(0, 0, 0, 0)

            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                        .padding(WindowInsets.navigationBars.asPaddingValues())
                )
            }
        }
    }
}