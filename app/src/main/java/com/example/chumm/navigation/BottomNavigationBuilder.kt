//package com.example.diaryday.navigation
//
//import androidx.compose.animation.AnimatedContentScope
//import androidx.compose.animation.AnimatedContentTransitionScope
//import androidx.compose.animation.EnterTransition
//import androidx.compose.animation.ExitTransition
//import androidx.compose.animation.ExperimentalAnimationApi
//import androidx.compose.animation.ExperimentalSharedTransitionApi
//import androidx.compose.animation.SharedTransitionScope
//import androidx.compose.animation.core.tween
//import androidx.compose.animation.fadeIn
//import androidx.compose.animation.fadeOut
//import androidx.compose.foundation.background
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.navigation.NavController
//import androidx.navigation.NavGraphBuilder
//import androidx.navigation.NavHostController
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.navigation
//import com.example.diaryday.R
//import com.example.diaryday.features.posts.ui.CustomGallery
//import com.example.diaryday.core.utils.DynamicStaturBar
//import com.example.diaryday.features.feed.FeedViewModel
//import com.example.diaryday.features.feed.ui.feed_screen.FeedScreen
//import com.example.diaryday.features.search.ui.SearchScreen
//import com.example.diaryday.features.mail.MailScreen
//import com.example.diaryday.features.posts.ui.CreatePostScreen
//import com.example.diaryday.features.profile.ProfileViewModel
//import com.example.diaryday.features.profile.ui.ProfileScreen
//import com.example.diaryday.features.search.ui.QueryScreen
//import java.time.LocalTime
//
//
//@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
//@Composable
//fun BottomNavigationBuilder(
//    bottomNavigationController : NavHostController,
//    navController: NavController,
//    sharedTransitionScope : SharedTransitionScope,
//    animatedContentScope : AnimatedContentScope,
//    sharedViewModel: FeedViewModel,
//
//
//    sharedTransitionScopeProfile : SharedTransitionScope,
//
//    animatedContenScopeProfile : AnimatedContentScope,
//
//    sharedIndexMyPostTabViewModel: ProfileViewModel,
//
//
//    sharedElement: SharedTransitionScope,
//    animatedContenScopeSearch: AnimatedContentScope
//
//
//    ) {
//    val isDay = LocalTime.now().hour in 6..17
//
//    NavHost(
//        navController = bottomNavigationController,
//        startDestination = BottomNavigationItem.Feed.route,
//        modifier = Modifier
//            .background(if(isDay) Color.White else Color.Black)
//    ) {
//        composable(
//            BottomNavigationItem.Feed.route,
//            enterTransition = {
//                EnterTransition.None
//            },
//            exitTransition = {
//                ExitTransition.None
//            },
//            popEnterTransition = {
//                EnterTransition.None
//            },
//            popExitTransition = {
//                ExitTransition.None
//            },
//        ) {
//            FeedScreen(
//                navController = navController,
//                bottomNavController = bottomNavigationController,
//                animatedContentScope = animatedContentScope,
//                sharedTransitionScope = sharedTransitionScope,
//                sharedViewModel = sharedViewModel
//            )
//        }
//
//        SearchTab(
//            navController = navController,
//            bottomNavigationController = bottomNavigationController,
//            sharedElement = sharedElement,
//            animatedContenScopeSearch = animatedContenScopeSearch
//
//        )
//
//
//        composable(
//            BottomNavigationItem.Mail.route,
//            enterTransition = {
//                EnterTransition.None
//            },
//            exitTransition = {
//                ExitTransition.None
//            },
//            popEnterTransition = {
//                EnterTransition.None
//            },
//            popExitTransition = {
//                ExitTransition.None
//            },
//        ) {
//            MailScreen(navController)
//        }
//
//        composable(
//            BottomNavigationItem.Profile.route,
//            enterTransition = {
//                EnterTransition.None
//            },
//            exitTransition = {
//                ExitTransition.None
//            },
//            popEnterTransition = {
//                EnterTransition.None
//            },
//            popExitTransition = {
//                ExitTransition.None
//            },
//        ) {
//            ProfileScreen(
//                navController,
//                sharedTransitionScopeProfile = sharedTransitionScopeProfile,
//                animatedContenScopeProfile = animatedContenScopeProfile,
//                sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
//                )
//        }
//
//
//
//    }
//
//}
//
//
//

//
//@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
//fun NavGraphBuilder.SearchTab(
//    navController: NavController,
//    bottomNavigationController: NavController,
//    sharedElement: SharedTransitionScope,
//    animatedContenScopeSearch: AnimatedContentScope
//
//) {
//    navigation(
//        startDestination = "search_tab",
//        route = BottomNavigationItem.Search.route
//    ) {
//        composable(
//            "search_tab",
//            enterTransition = {
//                EnterTransition.None
//            },
//            exitTransition = {
//                ExitTransition.None
//            },
//            popEnterTransition = {
//                EnterTransition.None
//            },
//            popExitTransition = {
//                ExitTransition.None
//            },
//        ) {
//            SearchScreen(
//                navController,
//                bottomNavController = bottomNavigationController,
//                sharedElement = sharedElement,
//                animatedContentScope = animatedContenScopeSearch
//
//            )
//        }
//
//        composable(
//            "search_query",
//            enterTransition = {
//                fadeIn()
//            },
//            exitTransition = {
//                ExitTransition.None
//            },
//            popEnterTransition = {
//                EnterTransition.None
//            },
//            popExitTransition = {
//                fadeOut()
//            }
//        ) {
//            QueryScreen(
//                navController,
//                bottomNavController = bottomNavigationController,
//                sharedElement = sharedElement,
//                animatedContentScope = animatedContenScopeSearch
//
//            )
//
//        }
//
//
//    }
//}