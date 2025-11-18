package com.example.chumm.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.chumm.core.ui.animation.shimmerLoading

@Composable
fun LoadingPosts(

) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(
                bottom = 20.dp
            )
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)

            ) {
                Box(
                    Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .shimmerLoading()

                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        Modifier
                            .width(150.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .shimmerLoading()
                    )
                    Box(
                        Modifier
                            .width(250.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))

                            .shimmerLoading()
                    )
                    Box(
                        Modifier
                            .width(200.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .shimmerLoading()
                    )
                }
            }
        }
    }
}