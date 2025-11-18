package com.example.chumm.features.feed.ui.feed_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.chumm.R
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.data.DTO.GetPostResponse
import com.example.chumm.features.feed.ui.feed_screen.components.Engagements


@Composable
fun FeedActions(
    sharedViewModel: FeedViewModel,
    postId: Int,
    item: GetPostResponse,
    isSheetOpenShare: (GetPostResponse) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(top = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .padding(start = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Engagements(
                    viewModel = sharedViewModel,
                    postId = item.post_id,
                    item = item
                )
            }
            Icon(
                painter = painterResource(R.drawable.share_1),
                contentDescription = null,
                modifier = Modifier
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        isSheetOpenShare(item)

                    }
                    .padding(end = 10.dp)
                    .size(30.dp),
                tint = Color.Gray,
            )
        }
    }
}