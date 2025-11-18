package com.example.chumm.features.profile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.chumm.R
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheetAvatar(
    itemTextColor: Color,
    colorItemSheet: Color
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center

        ) {
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)

            ) {

                Icon(
                    painter = painterResource(R.drawable.image),
                    contentDescription = null,
                    tint = itemTextColor,
                    modifier = Modifier
                        .size(30.dp)
                )
                Text(
                    text = "Thêm ảnh đại diện",
                    color = itemTextColor,
                    fontSize = 16.sp,

                    )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheetChange(
    itemTextColor: Color,
    colorItemSheet: Color
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center

        ) {
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)

            ) {

                Icon(
                    painter = painterResource(R.drawable.image),
                    contentDescription = null,
                    tint = itemTextColor,
                    modifier = Modifier
                        .size(30.dp)
                )
                Text(
                    text = "Thêm ảnh đại diện",
                    color = itemTextColor,
                    fontSize = 16.sp,

                    )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetName(
    firstname: String,
    onchangedName: (String) -> Unit,
    isDay: Boolean,
    focusRequester: FocusRequester,
    focusManager: FocusManager,
    keyboardController: SoftwareKeyboardController?

) {
    val itemColor = if (isDay) Color.White else Color.Black

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Box(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.94f)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            TextField(
                value = firstname,
                onValueChange = onchangedName,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = itemColor,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                ),
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheetChangeAvatar(
    itemColor: Color,
    profileImage: String?,
    navController: NavController,
    isDisable: () -> Unit,
    bottomSheetState: SheetState

) {
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxWidth()
            .height(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxSize()
                ,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .padding(
                        top = 20.dp,
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        scope.launch {
                            bottomSheetState.hide()
                            isDisable()
                            navController.navigate("camera_screen") {
                                launchSingleTop = true
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart

            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp
                        )
                      ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.camera),
                        contentDescription = null,
                        modifier = Modifier
                            .size(35.dp),
                        tint = itemColor
                    )
                    Text(
                        text = "Chụp ảnh",
                        fontSize = 21.sp,
                        color = itemColor,
                        fontWeight = FontWeight(600)

                    )
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clickable(

                    ) {
                        scope.launch {
                            bottomSheetState.hide()
                            isDisable()

                            navController.navigate("select_photo_screen") {
                                launchSingleTop = true
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart

            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.gallery_image),
                        contentDescription = null,
                        modifier = Modifier
                            .size(35.dp),
                        tint = itemColor
                    )
                    Text(
                        text = "Chọn từ thư viện",
                        fontSize = 21.sp,
                        color = itemColor,
                        fontWeight = FontWeight(600)
                    )
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                contentAlignment = Alignment.CenterStart

            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    AsyncImage(
                        model = profileImage,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Xem ảnh",
                        fontSize = 21.sp,
                        color = itemColor,
                        fontWeight = FontWeight(600)
                    )
                }
            }
        }
    }
}