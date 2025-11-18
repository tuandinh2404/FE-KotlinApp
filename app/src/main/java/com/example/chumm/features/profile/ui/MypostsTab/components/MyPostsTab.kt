package com.example.chumm.features.profile.ui.MypostsTab.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.chumm.R
import com.example.chumm.core.ui.LoadingPosts
import com.example.chumm.core.utils.FormatTimeAgo
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.features.profile.data.GetUserPosts
import com.example.chumm.features.profile.data.GetUserPostsItem
import com.example.chumm.features.profile.ui.components.PlayerVideo
import com.google.gson.Gson
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalTime


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MyPostsTab(
    scrollState: LazyListState,
    myPost: List<GetUserPosts>,
    isLoading: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    navController: NavController,
    sharedIndexMyPostTabViewModel: ProfileViewModel,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit

) {
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if(isDay) Color.White else Color.Black
    val itemColor = if(isDay) Color.Black else Color.White

    LaunchedEffect(scrollState) {
        snapshotFlow {
            scrollState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex != null) {
                    val totalItems = scrollState.layoutInfo.totalItemsCount

                    if (lastVisibleIndex >= totalItems - 3 && !isLoadingMore) {
                        sharedIndexMyPostTabViewModel.loadMorePosts()
                    }
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        state = scrollState,
        contentPadding = PaddingValues(bottom = 50.dp)
    ) {
        if (isLoading && myPost.isEmpty()) {
            items(3) {
                LoadingPosts()
            }
        }
        items(
            myPost,
            key = { it.post_id }
        ) { item: GetUserPosts ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDay) Color(0xFFd7d7d7) else Color(0xFF181a22),
                    )
                    .animateContentSize()
            )
            {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("MyTweetPostTabScreen/${item.post_id}/${item.uid}")
                        }
                        .background(backgroundColor, RoundedCornerShape(3.dp))
                        .animateContentSize()
                ) {
                    TabItemUser(
                        item = item,
                        uid =  item.uid,
                        createat =  item.createat,
                        avatar =  item.profileimage,
                        itemColor = itemColor
                    )
                    TabContext(
                        context = item.context,
                        itemColor = itemColor
                    )

                    TabMedia(
                        postId = item.post_id,
                        mediaList = item.media,
                        navController = navController,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedContentScope = animatedContentScope,
                        sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
                    )

                    TabAction(
                    )
                }
            }
        }
        if(isLoadingMore) {
            item {
                LoadingPosts()
            }
        }
        if(!isLoading && myPost.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(40.dp)
                    ,
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không có bài đăng nào",
                        color = if (isDay) Color.Black else Color.White,
                        fontSize = 25.sp
                    )
                }
            }
        }
    }
}