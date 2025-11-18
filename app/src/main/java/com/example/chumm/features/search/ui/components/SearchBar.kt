package com.example.chumm.features.search.ui.components

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.chumm.R


@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SearchBar(
    navController: NavController,
    searchQuery: String,
    onChangedSearch: (String) -> Unit,
    searchController: NavController,
    sharedElement: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    itemColor: Color
) {

    CenterAlignedTopAppBar(
        title = {
            Box(
                Modifier
                    .fillMaxWidth()
            ) {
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
                            )
                            .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                                searchController.navigate("search_query")
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                ,
                            contentAlignment = Alignment.Center,

                            ) {
                            TextField(
                                value = "",
                                onValueChange = {},
                                modifier = Modifier
                                    .fillMaxSize(),
                                enabled = false,
                                shape = RoundedCornerShape(10.dp),
                                placeholder = {
                                    Text(
                                        text = "Tìm kiếm",
                                        color = Color.Gray,
                                        fontSize = 15.sp,
                                        textAlign = TextAlign.Start
                                    )
                                },
                                textStyle = TextStyle(
                                    fontSize = 15.sp,
                                    color = Color.Black
                                ),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.search),
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier
                                            .size(25.dp)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.qr_scan_),
                                        contentDescription = null,
                                        tint = itemColor,
                                        modifier = Modifier
                                            .size(25.dp)
                                            .clickable(
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            ) {}
                                    )
                                },
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    containerColor = Color(0xFFdbd8db),
                                    disabledIndicatorColor = Color.Transparent,
                                ),
                            )
                        }
                    }
                }
            }

        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        ),
    )


}