package com.example.chumm.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import java.time.LocalTime
import com.example.chumm.R
import com.example.chumm.core.ui.animation.customOverScroll
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.features.profile.ui.components.ModalBottomSheetChangeAvatar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfile(
    navController: NavController,
    sharedProfileViewModel: ProfileViewModel

) {
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color(0xFFf1f0f0) else Color.Black
    val itemColor = if (isDay) Color.Black else Color.White

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isShowOpen by rememberSaveable { mutableStateOf(false) }
    val getUser by sharedProfileViewModel.userProfile.collectAsState()

    val state = rememberLazyListState()
    var overScrollOffset by remember { mutableFloatStateOf(0f) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        sharedProfileViewModel.getUserProfile()
    }


    val currentFirstname = getUser?.firstname ?: ""
    var firstname by remember { mutableStateOf(currentFirstname) }

    var uid by remember { mutableStateOf(getUser?.uid ?: "") }
    var bio by remember { mutableStateOf(getUser?.bio ?: "") }
    var profileImage by remember { mutableStateOf(getUser?.profileimage ?: "") }





    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Box(
                        Modifier
                    ) {
                        Text(
                            text = "Chỉnh sửa hồ sơ",
                            color = itemColor
                        )
                    }
                },
                navigationIcon = {
                    Icon(
                        painter = painterResource(R.drawable.left_back),
                        contentDescription = null,
                        modifier = Modifier
                            .size(30.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                navController.navigateUp()
                            },
                        tint = itemColor
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor,
                    scrolledContainerColor = backgroundColor
                ),
            )
        }
    ) { innerPadding ->
        if(isShowOpen) {
            ModalBottomSheet(
                sheetState = bottomSheetState,
                onDismissRequest = {
                    isShowOpen = false
                },
                containerColor = if(isDay) Color(0xFFf1f0f0) else Color(0xFF262626),
                windowInsets = WindowInsets(0, 0, 0, 0),
                dragHandle = {}
                ) {
                ModalBottomSheetChangeAvatar(
                    itemColor = itemColor,
                    profileImage = profileImage,
                    navController = navController,
                    isDisable = { isShowOpen = false },
                    bottomSheetState = bottomSheetState
                )
            }
        }

        if (getUser == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = itemColor)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .customOverScroll(
                        listState = state,
                        onNewOverScrollAmount = { amount ->
                            overScrollOffset = amount
                        }
                    )
                    .offset { IntOffset(0, overScrollOffset.roundToInt()) },
                state = state
            ) {
                item(key = "edit_profile") {
                    EditProfileItem(
                        firstname = firstname,
                        uid = uid,
                        bio = bio,
                        profileImage = profileImage,
                        background = backgroundColor,
                        itemColor = itemColor,
                        navController = navController,
                        isShowOpen = { isShowOpen = true }
                    )
                }
            }
        }
    }
}


@Composable
fun EditProfileItem(
    firstname: String,
    uid: String,
    bio: String,
    profileImage: String,
    background: Color,
    itemColor: Color,
    navController: NavController,
    isShowOpen: () -> Unit


) {
    Column(
     Modifier
         .fillMaxSize()
        ,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
        ) {

            ChangeAvatar(
                firstname = firstname,
                uid = uid,
                bio = bio,
                profileImage = profileImage,
                background = background,
                itemColor = itemColor,
                navController = navController,
                isShowOpen = isShowOpen
            )
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeAvatar(
    firstname: String,
    uid: String,
    bio: String,
    profileImage: String,
    background: Color,
    itemColor: Color,
    navController: NavController,
    isShowOpen: () -> Unit

) {
    val text = "Thay đổi ảnh"
    val radius = 60f
    val textSize = 20f
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color.White else Color.Black


    Box(
        modifier = Modifier
            .fillMaxWidth()

            .padding(top = 40.dp)
        ,
    ) {
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 30.dp)
                    .zIndex(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    Modifier
                        .size(70.dp)
                        .background(backgroundColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = profileImage,
                        contentDescription = null,
                        Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .clickable(
//                                indication = null,
//                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                isShowOpen()
                            }
                            .background(Color.Blue),
                        contentScale = ContentScale.Crop
                    )
                }
                Text(
                    text = "Thay đổi ảnh",
                    color = itemColor,
                    fontSize = 15.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
//                    style = TextStyle(
//                        shadow = Shadow(
//                            color = Color.Cyan.copy(alpha = 0.9f),
//                            offset = Offset(0f, 0f),
//                            blurRadius = 20f
//                        ),
//                    ),
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            isShowOpen()
                        }
                )

            }
            ChangeUser(
                firstname = firstname,
                uid = uid,
                bio = bio,
                itemColor = itemColor,
                navController = navController

            )
    }
}

@Composable
fun ChangeUser(
    firstname: String,
    uid: String,
    bio: String,
    itemColor: Color,
    navController: NavController


) {
    val isDay = LocalTime.now().hour in 6..17
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 30.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(20.dp)
                .background(
                    if (isDay) Color(0xFFf8f8f8) else Color(0xFF262626),
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center

        ) {
            Column(
                Modifier
                    .padding(30.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        navController.navigate("change_name") {
                            launchSingleTop = true
                        }
                    }

                ,
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(80.dp)
            ) {
                Text(
                    text = "Tên",
                    color = Color.Gray,
                    fontSize = 20.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold))
                )
                Text(
                    text = firstname,
                    color = itemColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight(700)
                )
            }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("change_bio") {
                                launchSingleTop = true
                            }
                        }
                    ,
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(50.dp)
                ) {
                    Text(
                        text = "Tiểu sử",
                        color = Color.Gray,
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold))
                    )
                    Text(
                        text = bio,
                        color = itemColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight(700)
                    )
                }
        }
        }

    }
}