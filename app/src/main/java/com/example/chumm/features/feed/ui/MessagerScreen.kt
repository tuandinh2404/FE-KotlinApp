package com.example.chumm.features.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import java.time.LocalTime
import com.example.chumm.R
import com.example.chumm.ViewModel.UserViewModel
import com.example.chumm.features.auth.LogoutViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagerScreen(
    navController: NavController,
    stackController: NavController,
    viewModel: LogoutViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {
    val isDay = LocalTime.now().hour in 6..17
    Box(
        Modifier
            .fillMaxSize()
            .background(if(isDay) Color.White else Color.Black)

    ) {
        Column(
            Modifier.fillMaxSize()
        ) {
            TopAppBar(
                title = {},
                navigationIcon = {
                    Icon(
                        painter = painterResource(R.drawable.left_back),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .padding(start = 7.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                navController.navigateUp()
                            },
                        tint = if (isDay) Color.Black else Color.White
                    )
                },
                actions = {
                    Icon(
                        painter = painterResource(R.drawable.homefill),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .padding(start = 7.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                viewModel.Logout {
                                    userViewModel.clearUser()
                                    stackController.navigate("OpenningScreen") {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }

                            },
                        tint = if (isDay) Color.Black else Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDay) Color.White else Color.Black
                )
            )
        }
    }
}