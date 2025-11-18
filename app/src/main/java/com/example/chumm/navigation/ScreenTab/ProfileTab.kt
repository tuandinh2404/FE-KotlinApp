package com.example.chumm.navigation.ScreenTab

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.features.profile.ui.ProfileScreen
import java.time.LocalTime


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun SharedTransitionScope.ProfileTab(
    navController: NavController,
    profileController: NavHostController,
    sharedTransitionScopeProfile : SharedTransitionScope,
    animatedContenScopeProfile : AnimatedContentScope,
    sharedIndexMyPostTabViewModel: ProfileViewModel,
) {
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color.White else Color.Black


    NavHost(
        navController = profileController,
        startDestination = "profile_tab",
        modifier = Modifier
            .background(backgroundColor)
    ) {
        composable(
            "profile_tab",
            enterTransition = {
                EnterTransition.None
            },
            exitTransition = {
                ExitTransition.None
            },
            popEnterTransition = {
                EnterTransition.None
            },
            popExitTransition = {
                ExitTransition.None
            },
        ) {
            ProfileScreen(
                navController,
                profileController = profileController,
                sharedTransitionScopeProfile = sharedTransitionScopeProfile,
                animatedContenScopeProfile = animatedContenScopeProfile,
                sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
            )
        }
    }
}