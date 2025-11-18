package com.example.chumm.features.profile.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.chumm.R
import com.example.chumm.core.utils.DynamicStaturBar
import java.time.LocalTime

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    navController: NavController
) {
    val isDay = LocalTime.now().hour in 6..17
    val state = rememberLazyListState()
    DynamicStaturBar()
    Box(
        Modifier
            .fillMaxSize()
            .zIndex(3f)
            .padding(
                WindowInsets.statusBars
                    .add(WindowInsets.navigationBars)
                    .asPaddingValues()
            )
            .background(Color.Blue)
    ) {
        Column(
            Modifier
                .fillMaxSize()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.back_setting),
                    contentDescription = null,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigateUp()
                        }
                        .size(30.dp)
                        .padding(
                            start = 10.dp
                        ),
                    tint = if(isDay) Color.Black else Color.White
                )
            }


        }

    }
}