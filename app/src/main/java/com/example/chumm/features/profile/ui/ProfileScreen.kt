package com.example.chumm.features.profile.ui

import android.util.Log
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.time.LocalTime
import com.example.chumm.R
import com.example.chumm.core.ui.animation.ScrollDirection
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.features.profile.ui.MypostsTab.components.MyPostsTab
import com.example.chumm.features.profile.ui.components.HeaderProfile
import com.example.chumm.features.profile.ui.components.ModalBottomSheetAvatar
import com.example.chumm.features.profile.ui.components.ModalBottomSheetChange
import com.example.chumm.features.profile.ui.components.TabRowProfile
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    profileController: NavController,
    sharedTransitionScopeProfile: SharedTransitionScope,
    animatedContenScopeProfile: AnimatedContentScope,
    sharedIndexMyPostTabViewModel: ProfileViewModel
    ) {
    val myPost by sharedIndexMyPostTabViewModel.mypost.collectAsState()
    val getUserProfile by sharedIndexMyPostTabViewModel.userProfile.collectAsState()
    val isLoading by sharedIndexMyPostTabViewModel.isLoading.collectAsState()
    val isLoadingMore by sharedIndexMyPostTabViewModel.isLoadingMore.collectAsState()

    val name by sharedIndexMyPostTabViewModel.name.collectAsState()
    val uid by sharedIndexMyPostTabViewModel.uid.collectAsState()
    val avatar by sharedIndexMyPostTabViewModel.avatar.collectAsState()


    val isDay = remember { LocalTime.now().hour in 6..17 }
    val colorItemSheet by remember {
        derivedStateOf {
            if (isDay) Color(0xFFe2e2e2) else Color(
                0xFF3a3a3a
            )
        }
    }
    val itemTextColor by remember { derivedStateOf { if (isDay) Color.Black else Color.White } }
    val backgroundColor = remember(isDay) { if (isDay) Color.White else Color.Black }

    val state = rememberLazyListState()
    var overScrollOffset by remember { mutableFloatStateOf(0f) }

    val sheetStateSetting = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSettingAvatar by rememberSaveable { mutableStateOf(false) }

    val sheetStateChange = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSettingChange by rememberSaveable { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val fraction by remember {
        derivedStateOf { scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f) }
    }
    val tabRow = listOf(
        "Bài đăng",
        "Đã thích"
    )

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabRow.size },
    )

    val scrollState0 = rememberLazyListState()
    var currentVisiblePostId by remember { mutableStateOf<Int?>(null) }

    val scrollState1 = rememberLazyListState()

    val nestedScrollConnection = remember {
        var lockedDirection by mutableStateOf<ScrollDirection?>(null)
        var threshold = 10f
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if(source == NestedScrollSource.Drag && lockedDirection == null) {
                    val absX = abs(available.x)
                    val absY = abs(available.y)

                    if(absX > threshold || absY > threshold) {
                        lockedDirection = if(absX > absY) {
                            ScrollDirection.HORIZONTAL
                        } else {
                            ScrollDirection.VERTICAL
                        }
                    }
                }
                if(lockedDirection == ScrollDirection.HORIZONTAL) {
                    return Offset(0f, available.y)
                }
                if(lockedDirection == ScrollDirection.VERTICAL) {
                    val currentTabState = when (pagerState.currentPage) {
                        0 -> scrollState0
                        1 -> scrollState1
                        else -> scrollState0
                    }

                    if(available.y < 0) {
                        val canScrollOuter = state.canScrollForward
                        if(canScrollOuter) {
                            val consumed = state.dispatchRawDelta(-available.y)
                            return Offset(0f, -consumed)
                        }
                    }
                    if (available.y > 0) {
                        val isTabTop = currentTabState.firstVisibleItemIndex == 0 &&
                                currentTabState.firstVisibleItemScrollOffset == 0
                        if (isTabTop) {
                            val consumed = state.dispatchRawDelta(-available.y)
                            return Offset(0f, -consumed)
                        }
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if(source != NestedScrollSource.Drag) {
                    lockedDirection == null
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(Unit) {
        sharedIndexMyPostTabViewModel.getPostUser()
        sharedIndexMyPostTabViewModel.getUserProfile()
    }


    LaunchedEffect(scrollState0) {
        snapshotFlow {
            scrollState0.layoutInfo.visibleItemsInfo
                .maxByOrNull { itemInfo ->
                    val itemTop = itemInfo.offset
                    val itemBottom = itemTop + itemInfo.size
                    val viewportHeight = scrollState0.layoutInfo.viewportEndOffset

                    val visibleHeight = when {
                        itemTop < 0 && itemBottom > 0 -> itemBottom
                        itemTop >= 0 && itemBottom <= viewportHeight -> itemInfo.size
                        itemTop >= 0 && itemBottom > viewportHeight -> viewportHeight - itemTop
                        else -> 0
                    }
                    visibleHeight

                }?. key as? Int
        }
            .distinctUntilChanged()
            .collect { postId ->
                currentVisiblePostId = postId
                Log.d("FeedScreen", "Current visible post: $postId")
            }
    }





    if (showSettingAvatar ) {
        ModalBottomSheet(
            sheetState = sheetStateSetting,
            containerColor = if (isDay) Color(0xFFF5F5F5) else Color(0xFF262626),
            onDismissRequest = {
                showSettingAvatar = false
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            ModalBottomSheetAvatar(
                itemTextColor = itemTextColor,
                colorItemSheet = colorItemSheet
            )
        }
    }
    if (showSettingChange) {
        ModalBottomSheet(
            sheetState = sheetStateChange,
            containerColor = if (isDay) Color(0xFFF5F5F5) else Color(0xFF262626),
            onDismissRequest = {
                showSettingChange = false
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            ModalBottomSheetChange(
                itemTextColor = itemTextColor,
                colorItemSheet = colorItemSheet
            )
        }
    }


    Box(
        Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .nestedScroll(nestedScrollConnection),

        ) {
        Column(
            Modifier.fillMaxSize()
        ) {
            TopAppBar(
                title = {},
                actions = {
                    Icon(
                        painter = painterResource(R.drawable.setting),
                        contentDescription = null,
                        tint = itemTextColor,
                        modifier = Modifier
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                navController.navigate("SettingScreen")
                            }
                            .size(40.dp)
                            .padding(
                                end = 10.dp
                            )
                    )
                },
                navigationIcon = {
                    Icon(
                        painter = painterResource(R.drawable.user_add),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .padding(start = 10.dp),
                        tint = itemTextColor
                    )
                },
                scrollBehavior = scrollBehavior,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = 1f - fraction
                    },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDay) Color.White else Color.Black,
                    scrolledContainerColor = if (isDay) Color.White else Color.Black
                ),
            )
            LazyColumn(
                state = state,
                modifier = Modifier
                    .fillMaxSize()
//                    .customOverScroll(
//                        listState = state,
//                        onNewOverScrollAmount = { amount ->
//                            overScrollOffset = amount
//                        }
//                    )
//                    .offset { IntOffset(0, if(overScrollOffset.isFinite()) overScrollOffset.roundToInt() else 0)
//                            },
            ) {
                item(key = "profile_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        HeaderProfile(
                            navController = navController,
                            onClick = { showSettingAvatar = true },
                            sharedTransitionScopeProfile = sharedTransitionScopeProfile,
                            animatedContenScopeProfile = animatedContenScopeProfile,
                            isDay = isDay,
                            itemTextColor = itemTextColor,
                            onClickChange = { showSettingChange = true },
                            user = getUserProfile,
                            name = name,
                            uid = uid,
                            avatar = avatar
                        )
                    }
                }
                stickyHeader {
                    TabRowProfile(tabRow, pagerState, itemTextColor, backgroundColor)
                }
                item(key = "profile_body") {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight()
                    ) { page ->
                        when (page) {
                            0 -> MyPostsTab(
                                scrollState = scrollState0,
                                myPost,
                                isLoading,
                                navController = navController,
                                sharedTransitionScope = sharedTransitionScopeProfile,
                                animatedContentScope = animatedContenScopeProfile,
                                sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel,
                                isLoadingMore = isLoadingMore,
                                onLoadMore = { sharedIndexMyPostTabViewModel.loadMorePosts() }
                            )
                            1 -> LikedPosts(scrollState = scrollState1)
                        }
                    }
                }
            }
        }
    }
}




@Composable
fun LikedPosts(
    scrollState: LazyListState
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        state = scrollState

    ) {
        items(100) { i ->
            Text(
                text = "I'm dsadadasdasdadadad $i",
                fontSize = 25.sp
            )
        }
    }
}