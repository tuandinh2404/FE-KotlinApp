package com.example.chumm.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.chumm.features.splash.SplashScreen
import com.example.chumm.Components.WelcomeScreen.LoginScreen
import com.example.chumm.features.auth.ui.OpenningScreen
import com.example.chumm.features.auth.ui.RegisterScreen
import kotlinx.serialization.Serializable




@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Stack(navController: NavHostController) {
//    val nav3ViewModel = viewModel<NavViewModel>()
//    val mainBackStack = nav3ViewModel.mainbackStack


            NavHost(
                navController = navController,
                startDestination = "SplashScreen",
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)

            ) {
                composable("SplashScreen") {
                    SplashScreen(navController)
                }
                composable("OpenningScreen",
                    enterTransition = {
                        fadeIn(tween(400))
                    },
                    exitTransition = {
                        fadeOut(tween(400))
                    },
                    popEnterTransition = {
                        fadeIn(tween(400))
                    },
                    popExitTransition = {
                        fadeOut(tween(400))
                    }

                ) {
                    OpenningScreen(
                        navController,
                        onLogin = { navController.navigate("LoginScreen") },
                        onRegister = { navController.navigate("RegisterScreen") }
                        )
                }

                composable(
                    "RegisterScreen",
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Up,
                            tween(400)
                        ) + fadeIn(tween(400))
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
                            tween(400)
                        ) + fadeOut(tween(400))
                    }
                ) {
                    RegisterScreen(
                        navController,
                        onRegisterSuccess = { navController.navigate("OpenningScreen") },
                        onBack = { navController.popBackStack() }
                        )
                }
                composable(
                    "LoginScreen",
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Up,
                            tween(400)
                        ) + fadeIn(tween(400))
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
                            tween(400)
                        ) + fadeOut(tween(400))
                    }

                ) {
                    LoginScreen(
                        navController,
                        onLoginSuccess = { navController.navigate("NavigationBuilder") },
                        onBack = { navController.popBackStack() }
                        )
                }


                composable("NavigationBuilder"
                ) {
                    NavigationBuilder(
                        stackAuthController = navController
                    )
                }
    }

//    NavDisplay(
//        backStack = mainBackStack,
//        entryDecorators = listOf(
//            rememberSceneSetupNavEntryDecorator(),
//            rememberSavedStateNavEntryDecorator(),
//            rememberViewModelStoreNavEntryDecorator()
//        ),
//        modifier = Modifier
//                .fillMaxSize()
//               .background(Color.Black),
//        onBack = { mainBackStack.removeLastOrNull() },
//        entryProvider = entryProvider {
//            entry<Splass> {
//                val context = LocalContext.current
//                val tokenManager = remember { TokenManager(context) }
//                SplashScreen(
//                    tokenManager = tokenManager,
//                    onNavigate = { target ->
//                        mainBackStack.clear()
//                        mainBackStack.add(target)
//                    }
//                )
//            }
//            entry<Openning> {
//                OpenningScreen(
//                    OnLogin = { mainBackStack.add(Login) },
//                    onRegister = { mainBackStack.add(Register) }
//                )
//            }
//            entry<Login>(
//                metadata = NavDisplay.transitionSpec {
//                    slideInHorizontally { it } togetherWith slideOutHorizontally { it }
//                } + NavDisplay.popTransitionSpec {
//                    EnterTransition.None togetherWith slideOutHorizontally { it }
//                } + NavDisplay.predictivePopTransitionSpec {
//                    EnterTransition.None togetherWith slideOutHorizontally { it }
//                }
//            ) {
//                LoginScreen(
//                    onLoginSuccess = {
//                        mainBackStack.clear()
//                        mainBackStack.add(MainFlow)
//                    },
//                    onBack = { mainBackStack.removeLastOrNull()}
//                )
//            }
//            entry<Register>(
//                metadata = NavDisplay.transitionSpec {
//                        slideInHorizontally { it } togetherWith slideOutHorizontally { it }
//                } + NavDisplay.popTransitionSpec {
//                        EnterTransition.None togetherWith slideOutHorizontally { it }
//                } + NavDisplay.predictivePopTransitionSpec {
//                    EnterTransition.None togetherWith slideOutHorizontally { it }
//                }
//            ) {
//                RegisterScreen(
//                    onRegisterSuccess = {
//                        mainBackStack.clear()
//                        mainBackStack.add(MainFlow)
//                    },
//                    onBack = { mainBackStack.removeLastOrNull()}
//
//                )
//            }
//
//
//            entry<MainFlow> {
//                Navigation3()
//            }
//        }
//    )
}