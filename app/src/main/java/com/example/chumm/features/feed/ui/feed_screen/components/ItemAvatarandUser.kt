package com.example.chumm.features.feed.ui.feed_screen.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.chumm.R
import com.example.chumm.core.utils.FormatTimeRealTime
import java.time.LocalTime

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ItemAvatarandUser(
    uid:String,
    createat: String,
    profileimage: String?,
    onMoreClick: () -> Unit,
) {
    val isDay = LocalTime.now().hour in 6..17

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 5.dp, start = 7.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically

        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween

            ) {
                Row(
                    modifier = Modifier
                        .width(300.dp),
                    verticalAlignment = Alignment.CenterVertically,
                )
                {
                    //Avatar thay Box thành Image
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Gray)
                            .border(
                                width = 1.dp,
                                color = Color.Black.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .size(40.dp),
                        contentAlignment = Alignment.Center
                    )
                    {
                        AsyncImage(
                            model = profileimage,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                    }
                    Box(
                        modifier = Modifier
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text(
                            text = uid,
                            color = if (isDay) Color.Black else Color.White,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight(800),
                            fontFamily = FontFamily(Font(R.font.nunito_bold))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text(
                            text = FormatTimeRealTime(createat),
                            color = Color.Gray,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight(800),
                            fontFamily = FontFamily.Default
                        )
                    }
                }
                IconButton(
                    onClick = {
                        onMoreClick()
                    },
                    modifier = Modifier
                ) {
                    Icon(
                        painter = painterResource(R.drawable.more),
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier
                            .size(25.dp)
                    )
                }
            }
        }
    }
}