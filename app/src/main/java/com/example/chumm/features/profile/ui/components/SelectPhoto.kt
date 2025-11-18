package com.example.chumm.features.profile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.time.LocalTime
import com.example.chumm.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectPhoto(
    navController: NavController
) {
    val context = LocalContext.current
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if(isDay) Color.White else Color.Black
    val itemColor = if(isDay) Color.Black else Color.White
    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    Icon(
                        painter = painterResource(R.drawable.down),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
            )
        }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(backgroundColor)
        ) {

        }
    }
}