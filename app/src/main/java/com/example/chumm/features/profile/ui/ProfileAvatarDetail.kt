package com.example.chumm.features.profile.ui

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.ProfileAvatarDetail(
    avatar: String?,
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope

) {
    val roundedCornerShapeAnimation by animatedContentScope.transition
        .animateDp { enterExit ->
            when (enterExit) {
                EnterExitState.PreEnter -> 200.dp
                EnterExitState.Visible -> 200.dp
                EnterExitState.PostExit -> 200.dp

            }
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                navController.navigateUp()
            }
            .background(Color.Black),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 150.dp)
                .clip(CircleShape)

        ) {
            ViewAvatar(
                avatar = avatar,
                sharedTransitionScope = sharedTransitionScope,
                animatedContentScope = animatedContentScope
            )
        }

        Box(
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            SharedProfile()
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.ViewAvatar(
    avatar: String?,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope
) {

    AsyncImage(
        model = avatar,
        contentDescription = null,
        modifier = Modifier
            .size(370.dp)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {}
            .clip(CircleShape)
            .sharedElement(
                state = rememberSharedContentState(key = "avatarImage"),
                animatedVisibilityScope = animatedContentScope,
                boundsTransform = { _, _ ->
                    tween(
                        durationMillis = 350,
                        easing = FastOutSlowInEasing
                    )
                },
                clipInOverlayDuringTransition = OverlayClip(
                    clipShape = CircleShape
                ),
                renderInOverlayDuringTransition = true
            ),
        contentScale = ContentScale.Crop

    )
}

@Composable
private fun SharedProfile(

) {
    Column(
        Modifier
            .fillMaxWidth()
    ) {
        Box(
            Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Chia sẻ trang cá nhân",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight(600)
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
        ) {

        }
    }
}