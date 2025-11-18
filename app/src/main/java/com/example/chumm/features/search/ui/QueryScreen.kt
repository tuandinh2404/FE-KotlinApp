package com.example.chumm.features.search.ui

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.chumm.R
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun QueryScreen(
    navController: NavController,
    searchController: NavController,
    sharedElement: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope

) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color.White else Color.Black
    val itemColor = if (isDay) Color.Black else Color.White

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Box(
        Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource  = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()
            }
            .padding(
                WindowInsets.statusBars
                    .asPaddingValues()
            )
            .background(backgroundColor)
    ) {
        Column(
            Modifier
                .fillMaxSize()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 2.dp,
                        end = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.left_2),
                    contentDescription = null,
                    modifier = Modifier
                        .size(35.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },

                        ) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            searchController.navigateUp()
                        },
                    tint = itemColor
                )
                with(sharedElement) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(key = "search"),
                                animatedVisibilityScope = animatedContentScope,
                                clipInOverlayDuringTransition = OverlayClip(
                                    clipShape = RoundedCornerShape(10.dp)
                                ),
                                renderInOverlayDuringTransition = true
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                ,
                                shape = RoundedCornerShape(10.dp),
                                placeholder = {
                                    Text(
                                        text = "Tìm kiếm",
                                        color = Color.Gray,
                                        fontSize = 15.sp,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                },
                                textStyle = TextStyle(
                                    fontSize = 15.sp,
                                    color = Color.Black
                                ),
                                singleLine = true,
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    containerColor = Color(0xFFdbd8db),
                                    cursorColor = Color.Black
                                ),
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.search),
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier
                                            .size(25.dp)
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}