package com.example.chumm.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.chumm.features.profile.ProfileViewModel
import java.time.LocalTime


@Composable
fun BottomNavigationBar(
    navController: NavController,
    bottomController: NavController,
    selected: BottomNavigationItem,
    onTabSelected: (BottomNavigationItem) -> Unit,
    modifier: Modifier,
    sharedIndexMyPostTabViewModel: ProfileViewModel

) {
    val getAvatar by  sharedIndexMyPostTabViewModel.avatar.collectAsState()
    val getUser by sharedIndexMyPostTabViewModel.userProfile.collectAsState()


    val isDay = LocalTime.now().hour in 6..17
    val barColor = if (isDay) Color.White else Color(0xFF2c2f36)
    val ItemColor = if (isDay) Color.Black else Color.White

    val scale by animateFloatAsState(
        targetValue = if(selected == BottomNavigationItem.Profile) 0.95f else 1f,
        animationSpec = tween(150)
    )

    val avatar = getUser?.profileimage ?: getAvatar ?: ""

    LaunchedEffect(Unit) {
        sharedIndexMyPostTabViewModel.getUserProfile()
    }


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {}
            .background(barColor),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 13.dp, start = 30.dp)
            ,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    ,
                verticalAlignment = Alignment.CenterVertically,

            ) {
                CustomBottomItem(
                    icon = if (selected == BottomNavigationItem.Feed) {
                        BottomNavigationItem.Feed.selectedIcon
                    } else {
                        BottomNavigationItem.Feed.icon
                    },
                    isSelected = selected == BottomNavigationItem.Feed,
                    onClick = {
                        onTabSelected(BottomNavigationItem.Feed)
                    },
                    tintColorIcon = if (selected == BottomNavigationItem.Feed) ItemColor else Color.Gray,
                    modifier = Modifier.padding(horizontal=17.dp)
                )

                CustomBottomItem(
                    icon = if (selected == BottomNavigationItem.Search) {
                        BottomNavigationItem.Search.selectedIcon
                    } else {
                        BottomNavigationItem.Search.icon
                    },
                    isSelected = selected == BottomNavigationItem.Search,
                    onClick = {
                        onTabSelected(BottomNavigationItem.Search)
                    },
                    tintColorIcon = if (selected == BottomNavigationItem.Search) ItemColor else Color.Gray,
                    modifier = Modifier.padding(horizontal=17.dp)
                )


                Box(
                    Modifier
                        .padding(horizontal=17.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = {
                                        navController.navigate(BottomNavigationItem.CreatePost.route)
                                    },
                                    onTap = {
                                        navController.navigate(BottomNavigationItem.CreatePost.route)
                                    }
                                )

                            },
                        contentAlignment = Alignment.Center


                    ) {
                        Icon(
                            painter = painterResource(BottomNavigationItem.CreatePost.icon),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = ItemColor
                        )
                    }
                }

                CustomBottomItem(
                    icon = if (selected == BottomNavigationItem.Mail) {
                        BottomNavigationItem.Mail.selectedIcon
                    } else {
                        BottomNavigationItem.Mail.icon
                    },
                    isSelected = selected == BottomNavigationItem.Mail,
                    onClick = {
                        onTabSelected(BottomNavigationItem.Mail)
                    },
                    tintColorIcon = if (selected == BottomNavigationItem.Mail) ItemColor else Color.Gray,
                    modifier = Modifier.padding(horizontal=17.dp)

                )

                Box(
                    Modifier
                        .padding(horizontal=17.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                onTabSelected(BottomNavigationItem.Profile)
                            }
                        ,
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .scale(scale)
                                .border(
                                    if (selected == BottomNavigationItem.Profile) 1.dp else 0.dp,
                                    Color.Gray,
                                    CircleShape
                                )
                        ) {
                            if (getAvatar.isNullOrEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(Color.Gray, CircleShape)
                                )
                            } else {
                                AsyncImage(
                                    model = avatar,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CustomBottomItem(
    icon: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    tintColorIcon: Color,
    modifier : Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if(isSelected) 1.2f else 1f,
        animationSpec = tween(250)
    )

    Box(
        modifier = Modifier
            .size(60.dp)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                onClick()
            }
//            .background(backgoundColor)
        ,
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier
                .size(35.dp),
            tint = tintColorIcon
        )
    }

}
