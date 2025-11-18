package com.example.chumm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.chumm.navigation.Stack
import dagger.hilt.android.AndroidEntryPoint
import com.example.chumm.core.utils.DynamicStaturBar

@OptIn(ExperimentalFoundationApi::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        installSplashScreen()
        enableEdgeToEdge()
        window.setBackgroundDrawableResource(R.color.black)
        setContent {
            CompositionLocalProvider(
                LocalOverscrollConfiguration provides null
            ) {
                val navController = rememberNavController()
                DynamicStaturBar()
                Stack(navController = navController)
            }
        }
    }
}

