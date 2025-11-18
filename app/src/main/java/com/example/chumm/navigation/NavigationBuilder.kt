package com.example.chumm.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chumm.features.posts.ui.CustomGallery
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.feed.data.DTO.GetPostsItem
import com.example.chumm.features.feed.ui.FeedDetailScreen
import com.example.chumm.features.profile.ui.components.CameraScreen
import com.example.chumm.features.posts.ui.CreatePostScreen
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.features.profile.ui.ChangeUsers.ChangeBio
import com.example.chumm.features.profile.ui.ChangeUsers.ChangeName
import com.example.chumm.features.profile.ui.EditProfile
import com.example.chumm.features.profile.ui.MypostsTab.MyTweetPostTab
import com.example.chumm.features.profile.ui.ProfileAvatarDetail
import com.example.chumm.features.profile.ui.SettingScreen
import com.example.chumm.features.profile.ui.components.SelectPhoto
import com.example.chumm.features.search.ui.MessagerScreen
import com.example.chumm.features.tweet.ui.tweet_post_screen.TweetPostScreen
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalTime


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun NavigationBuilder(
    stackAuthController: NavHostController
) {
    val navigationController = rememberNavController()

    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if(isDay) Color.White else Color.Black
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val sharedViewModel: FeedViewModel = hiltViewModel(activity)
    val sharedIndexMyPostTabViewModel: ProfileViewModel = hiltViewModel(LocalContext.current as ComponentActivity)
    val sharedProfileViewModel: ProfileViewModel = hiltViewModel(activity)


    SharedTransitionLayout {
        val sharedTransitionScopeInstance = this


        NavHost(
            navController = navigationController,
            startDestination = "MainScreen",
            modifier = Modifier
                .background(backgroundColor)
            ) {
            composable(
                route = "MainScreen"
            ) {
                Main(
                    navController = navigationController,
                    sharedTransitionScope = sharedTransitionScopeInstance,
                    animatedContentScope = this@composable,
                    sharedViewModel = sharedViewModel,
                    sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel,
                    )
            }
            composable(
                route = "FeedDetailScreen/{postId}/{mediaList}/{startIndex}",
                arguments = listOf(
                    navArgument("postId") {
                        type = NavType.IntType
                    },
                    navArgument("mediaList") {
                        type = NavType.StringType
                    },
                    navArgument("startIndex") {
                        type = NavType.IntType
                    }
                ),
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

            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getInt("postId") ?: 0
                val mediaListJson =
                    Uri.decode(backStackEntry.arguments?.getString("mediaList") ?: "[]")
                val startIndex = backStackEntry.arguments?.getInt("startIndex") ?: 0
                val mediaList: List<GetPostsItem> = Gson().fromJson(
                    mediaListJson,
                    object : TypeToken<List<GetPostsItem>>() {}.type
                )
                FeedDetailScreen(
                    navController = navigationController,
                    postId = postId,
                    mediaList = mediaList,
                    startIndex = startIndex,
                    animatedContentScope = this@composable,
                    sharedTransitionScope = sharedTransitionScopeInstance,
                    onBack = { navigationController.navigateUp() },
                    sharedViewModel = sharedViewModel

                )
            }

            composable(
                route = "SettingScreen",
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        tween(450)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        tween(450)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        tween(450)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        tween(500)
                    )
                },
            ) {
                SettingScreen(navController = navigationController)
            }
            composable(
                route = "MessagerScreen",
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        tween(450)
                    )
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        tween(500)
                    )
                },
            ) {
                MessagerScreen(
                    navController = navigationController,
                    stackController = stackAuthController
                    )
            }

            composable(
                BottomNavigationItem.CreatePost.route,
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        tween(450)
                    )
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        tween(450)
                    )
                }
            ) {
                CreatePostScreen(
                    navController = navigationController,
                    sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
                )
            }
            composable("custom_gallery",
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        tween(600)
                    )
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        tween(600)
                    )
                }
            ) {
                CustomGallery(
                    navController = navigationController,
                )
            }
            composable("FeedPostScreen/{postId}/{uid}",
                arguments = listOf(
                    navArgument("postId") {
                        type = NavType.IntType
                    },
                    navArgument("uid") {
                        type = NavType.StringType
                    }
                ),

                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        tween(450)
                    )
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        tween(500)
                    )
                },
                ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getInt("postId") ?: 0
                val uid = backStackEntry.arguments?.getString("uid") ?: ""
                TweetPostScreen(
                    postId = postId,
                    uid = uid,
                    navController = navigationController,
                    sharedTransitionScope = sharedTransitionScopeInstance,
                    animatedContentScope = this,
                    sharedViewModel = sharedViewModel
                )
            }
            composable("DetailProfile/{avatar}",
                arguments = listOf(
                    navArgument("avatar") {
                        type = NavType.StringType
                    }
                ),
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

                ) { backStackEntry ->
                val avatar = Uri.decode(backStackEntry.arguments?.getString("avatar") ?: "")
                ProfileAvatarDetail(
                    avatar = avatar,
                    navController = navigationController,
                    sharedTransitionScope = sharedTransitionScopeInstance,
                    animatedContentScope = this@composable
                )
            }
            composable("EditProfile",
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        tween(450)
                    )
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        tween(500)
                    )
                },
            ) {
                EditProfile(
                    navController = navigationController,
                    sharedProfileViewModel = sharedProfileViewModel
                    )
            }

            composable("MyTweetPostTabScreen/{postId}/{uid}",
                arguments = listOf(
                    navArgument("postId") {
                        type = NavType.IntType
                    },
                    navArgument("uid") {
                        type = NavType.StringType
                    }
                ),

                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        tween(450)
                    )
                },
                exitTransition = {
                    ExitTransition.None
                },
                popEnterTransition = {
                    EnterTransition.None
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        tween(500)
                    )
                },
            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getInt("postId") ?: 0
                val uid = backStackEntry.arguments?.getString("uid") ?: ""
                MyTweetPostTab(
                    postId = postId,
                    uid = uid,
                    navController = navigationController,
                    sharedTransitionScope = sharedTransitionScopeInstance,
                    animatedContentScope = this,
                    sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
                )
            }
            ChangeUser(
                navController = navigationController,
                sharedProfileViewModel = sharedProfileViewModel
            )

        }
    }
}

fun NavGraphBuilder.ChangeUser(
    navController: NavHostController,
    sharedProfileViewModel: ProfileViewModel
) {
    composable("change_name",
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                tween(450)
            )
        },
        exitTransition = {
            ExitTransition.None
        },
        popEnterTransition = {
            EnterTransition.None
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                tween(500)
            )
        },
        ) {
        ChangeName(
            navController = navController,
            sharedProfileViewModel = sharedProfileViewModel
        )
    }

    composable("change_bio",
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                tween(450)
            )
        },
        exitTransition = {
            ExitTransition.None
        },
        popEnterTransition = {
            EnterTransition.None
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                tween(500)
            )
        },
    ) {
        ChangeBio(
            navController = navController,
            sharedProfileViewModel = sharedProfileViewModel
        )
    }
    composable(
        "camera_screen",
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Up,
                tween(450)
            )
        },
        exitTransition = {
            ExitTransition.None
        },
        popEnterTransition = {
            EnterTransition.None
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Down,
                tween(450)
            )
        }
    ) {
        CameraScreen()
    }
    composable(
        "select_photo_screen",
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Up,
                tween(450)
            )
        },
        exitTransition = {
            ExitTransition.None
        },
        popEnterTransition = {
            EnterTransition.None
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Down,
                tween(450)
            )
        }
    ) {
        SelectPhoto(
            navController = navController
        )
    }


}

