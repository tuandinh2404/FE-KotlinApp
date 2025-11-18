package com.example.chumm.features.feed.ui.feed_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.chumm.features.profile.ProfileViewModel
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import com.example.chumm.core.ui.animation.ScrollDirectionLocker
import com.example.chumm.core.ui.animation.alwaysBlockVerticalWhenHorizontal
import com.example.chumm.core.ui.animation.blockVerticalWhenHorizontal
import com.example.chumm.core.ui.animation.customOverScroll
import com.example.chumm.core.ui.animation.lockScrollDirection
import com.example.chumm.core.ui.animation.ultraSensitiveHorizontalPriority
import com.example.chumm.features.profile.data.UserProfile
import java.time.LocalTime
import kotlin.math.roundToInt


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteStory(
    sharedIndexMyPostTabViewModel: ProfileViewModel,
    sharedLocker: ScrollDirectionLocker
) {
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if(isDay) Color.White else Color.Black
    val itemColor = if(isDay) Color.Black else Color.White
    val getAvatarFromDataStore by sharedIndexMyPostTabViewModel.avatar.collectAsState()
    val getUser by sharedIndexMyPostTabViewModel.userProfile.collectAsState()


    val listState = rememberLazyListState()
    var overScrollOffset by remember { mutableFloatStateOf(0f) }

    Box(
        Modifier
            .fillMaxWidth()

    ) {
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(blockVerticalWhenHorizontal(sharedLocker, threshold = 0.1f))
                .customOverScroll(
                    listState = listState,
                    onNewOverScrollAmount = { amount ->
                        overScrollOffset = amount
                    }
                )
                .offset { IntOffset(0, overScrollOffset.roundToInt()) }
        ) {
            item {
                CurrentItemStory(
                    getAvatar = getAvatarFromDataStore,
                    user = getUser
                )
            }
            items(11) { note ->
                ItemStory(
                    itemColor = itemColor
                )
            }
        }
    }
}


@Composable
private fun CurrentItemStory(
    getAvatar: String?,
    user: UserProfile?
) {
    val avatar = user?.profileimage ?: getAvatar ?: ""
    Box(
        modifier = Modifier
            .padding(10.dp)
    ) {
        Box(
            Modifier
                .size(80.dp)
                .clip(CircleShape)
        ) {
            if (getAvatar.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray)
                )
            } else {
                AsyncImage(
                    model = avatar,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ItemStory(
    itemColor: Color
) {
    Box(
        modifier = Modifier
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(itemColor, CircleShape)
        )
    }
}