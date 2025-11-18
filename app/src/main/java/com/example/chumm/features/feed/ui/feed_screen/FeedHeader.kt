package com.example.chumm.features.feed.ui.feed_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.chumm.R
import androidx.compose.ui.text.font.Font

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedHeader(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    isDay: Boolean,
    fraction: Float,
    itemColor: Color
) {
    TopAppBar(
        navigationIcon = {},
        title = {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.CenterStart
            )
            {
                Text(
                    text = "Chumm",
                    fontSize = 25.sp,
                    fontFamily = FontFamily(Font(R.font.specialgothicexpandedoneregular)),
                    color = itemColor,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = 1f - fraction
                        },
                )
            }
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 15.dp)
            ) {
                Icon(
                    painterResource(R.drawable.messager),
                    contentDescription = null,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("MessagerScreen")
                        }
                        .size(30.dp),
                    tint = Color.Gray
                )
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (isDay) Color.White.copy(alpha = 0.8f) else Color.Black,
            scrolledContainerColor = if (isDay) Color.White else Color.Black
        ),
        modifier = Modifier
            .graphicsLayer {
                alpha = 1f - fraction
            }
            .background(if (isDay) Color.White.copy(alpha = 0.8f) else Color.Black),
    )
}