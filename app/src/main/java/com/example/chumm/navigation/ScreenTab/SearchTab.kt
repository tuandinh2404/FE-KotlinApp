package com.example.chumm.navigation.ScreenTab

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.chumm.features.search.ui.QueryScreen
import com.example.chumm.features.search.ui.SearchScreen
import java.time.LocalTime


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun SearchTab(
    navController: NavController,
    searchController: NavHostController,
) {
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if(isDay) Color.White else Color.Black
    SharedTransitionLayout {
        val sharedElementTransitions = this
        NavHost(
            navController = searchController,
            startDestination = "search_tab",
            modifier = Modifier
                .background(backgroundColor)
        ) {
            composable(
                "search_tab",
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
                SearchScreen(
                    navController,
                    searchController = searchController,
                    sharedElement = sharedElementTransitions,
                    animatedContentScope = this

                )
            }

            composable(
                "search_query",
                enterTransition = {
                    fadeIn()
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    fadeOut()
                }
            ) {
                QueryScreen(
                    navController,
                    searchController = searchController,
                    sharedElement = sharedElementTransitions,
                    animatedContentScope = this

                )
            }
        }
    }
}