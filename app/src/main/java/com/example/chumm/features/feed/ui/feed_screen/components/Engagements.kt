package com.example.chumm.features.feed.ui.feed_screen.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chumm.R
import com.example.chumm.core.utils.formatCount
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.data.DTO.GetPostResponse

@Composable
fun Engagements(
    viewModel: FeedViewModel,
    postId: Int,
    item: GetPostResponse
) {
    Row(
        modifier = Modifier
            .padding(start = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Icon(
                painter = if(item.isLiked) {
                    painterResource(R.drawable.hearts_filll)
                } else {
                    painterResource(R.drawable.heart)
                },
                contentDescription = null,
                modifier = Modifier
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        viewModel.toggleLike(postId)
                    }
                    .size(30.dp),
                tint = if(item.isLiked) Color.Red else Color.Gray
            )
            Text(
                text = formatCount(item.like_count.toInt()),
                fontSize = 14.sp,
                color = if(item.isLiked) Color.Red else Color.Gray
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.chatteardroplight),
                contentDescription = null,
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer(scaleX = -1f),
                tint = Color.Gray
            )
            Text(
                text = formatCount(item.comment_count.toInt()),
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.barchart),
                contentDescription = null,
                modifier = Modifier
                    .size(26.dp),
                tint = Color.Gray
            )
            Text(
                text = "11",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}