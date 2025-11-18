package com.example.chumm.navigation.ScreenTab

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.chumm.features.mail.MailScreen
import androidx.navigation.compose.composable



@Composable
fun MailTab(
    navController: NavController,
    mailController: NavHostController,
) {
    NavHost(
        navController = mailController,
        startDestination = "mail_tab",
    ) {
        composable(
            "mail_tab",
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
            MailScreen(navController)
        }
    }
}