package com.example.chumm.navigation.ScreenTab

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.ui.feed_screen.FeedScreen
import com.example.chumm.features.profile.ProfileViewModel


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun FeedTab(
    navController: NavController,
    feedController: NavHostController,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    sharedViewModel: FeedViewModel,
    isPostVisible: Boolean = true,
    sharedIndexMyPostTabViewModel: ProfileViewModel
) {
    NavHost(
        navController = feedController,
        startDestination = "feed_tab",
    ) {
        composable(
            "feed_tab",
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
            FeedScreen(
                navController = navController,
                feedController = feedController,
                animatedContentScope = animatedContentScope,
                sharedTransitionScope = sharedTransitionScope,
                sharedViewModel = sharedViewModel,
                isPostVisible = isPostVisible,
                sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
            )
        }
    }

}