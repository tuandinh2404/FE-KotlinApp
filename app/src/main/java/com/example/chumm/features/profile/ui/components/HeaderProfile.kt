package com.example.chumm.features.profile.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.chumm.R
import com.example.chumm.features.profile.data.UserProfile

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
 fun HeaderProfile(
    navController: NavController,
    onClick: () -> Unit,
    sharedTransitionScopeProfile: SharedTransitionScope,
    animatedContenScopeProfile: AnimatedContentScope,
    isDay: Boolean,
    itemTextColor: Color,
    onClickChange: () -> Unit,
    user: UserProfile?,
    name: String?,
    uid: String?,
    avatar: String?
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isDay) Color.White else Color.Black),

        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(50.dp)
        ) {
            Avatar(
                navController = navController,
                onClick = onClick,
                sharedTransitionScopeProfile = sharedTransitionScopeProfile,
                animatedContenScopeProfile = animatedContenScopeProfile,
                avatar = user?.profileimage ?: avatar ?: ""
            )

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Follow(
                    followers = user?.followers_id ?: 0,
                    following = user?.following_id ?: 0,
                    itemTextColor
                )


                Box(
                    Modifier
                        .width(100.dp)
                        .height(25.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("EditProfile") {
                                launchSingleTop = true
                            }
                        }
                        .background(Color(0xFFC0BDBD), RoundedCornerShape(7.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chỉnh sửa",
                        color = itemTextColor,
                        fontWeight = FontWeight(600)
                    )
                }
            }
        }

        UsersIdAndBiography(
            itemTextColor = itemTextColor,
            onClickChange,
            name = user?.firstname ?: name ?: "",
            uid = user?.uid ?: uid ?: "",
            bio = user?.bio
        )
    }
}



@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun Avatar(
    navController: NavController,
    onClick: () -> Unit,
    sharedTransitionScopeProfile: SharedTransitionScope,
    animatedContenScopeProfile: AnimatedContentScope,
    avatar: String?
) {
    Box(
        modifier = Modifier
            .padding(
                top = 20.dp,
                start = 10.dp
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        if (avatar != null && avatar.isNotEmpty()) {
                            val encoded = Uri.encode(avatar)
                            navController.navigate("DetailProfile/${encoded}")
                        }
                    },
                    onTap = {
                        if (avatar.isNullOrEmpty()) {
                            onClick()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
        ) {
            if (avatar.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray.copy(alpha = 0.6f))
                        .border(
                            width = 1.dp,
                            color = Color.Gray,
                            shape = CircleShape
                        )
                )
            } else {
                with(sharedTransitionScopeProfile) {
                    AsyncImage(
                        model = avatar,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .sharedElement(
                                state = rememberSharedContentState(key = "avatarImage"),
                                animatedVisibilityScope = animatedContenScopeProfile,
                                boundsTransform = { _, _ ->
                                    tween(
                                        durationMillis = 350,
                                        easing = FastOutSlowInEasing
                                    )
                                },
                                clipInOverlayDuringTransition = OverlayClip(
                                    clipShape = CircleShape
                                )
                            ),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        if(avatar != null && avatar.isNotEmpty()) {
            Box(
                modifier = Modifier

                    .offset(x = (3).dp, y = (1).dp)
                    .align(Alignment.BottomEnd)
                    .zIndex(1f)
            ) {
                Box(
                    Modifier
                        .size(25.dp)

                        .clip(CircleShape)
                        .background(Color.Gray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.addblack),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(15.dp)
                    )
                }
            }
        }
    }

}


@Composable
private fun Follow(
    followers: Int,
    following: Int,
    itemTextColor: Color
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                bottom = 10.dp
            ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(30.dp)

        ) {

            Column(
                Modifier
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {}
            ) {
                Text(
                    text = followers.toString(),
                    color = itemTextColor,
                    fontSize = 18.sp
                )
                Text(
                    text = "Người theo dõi",
                    color = Color.Gray

                )
            }
//                        Divider(
//                            color = Color.Gray,
//                            modifier = Modifier
//                                .width(1.dp)
//                                .height(40.dp)
//                        )
            Column(
                Modifier
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {}
            ) {
                Text(
                    text = following.toString(),
                    color = itemTextColor,
                    fontSize = 18.sp

                )
                Text(
                    text = "Đang theo dõi",
                    color = Color.Gray
                )
            }
        }

    }
}

@Composable
private fun UsersIdAndBiography(
    itemTextColor: Color,
    onClickChange: () -> Unit,
    name: String?,
    uid: String?,
    bio: String?
) {
    Column(
        modifier = Modifier
            .padding(
                top = 10.dp,
                start = 10.dp
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
             modifier = Modifier
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    onClickChange()
                }
        ) {
            Text(
                text = name ?: "",
                fontSize = 28.sp,
                fontWeight = FontWeight(800),
                color = itemTextColor
            )
            Icon(
                painter = painterResource(R.drawable.down),
                contentDescription = null,
                modifier = Modifier
                    .size(20.dp),
                tint = itemTextColor
            )
        }
        Text(
            text = uid ?: "",
            fontSize = 15.sp,
            color = Color.Gray,
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
        )
        if(!bio.isNullOrBlank()){
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.97f)
                    .padding(top = 10.dp)

            ) {
                Text(
                    text = bio,
                    fontSize = 15.sp,
                    color = itemTextColor,
                )
            }
        }
    }

}