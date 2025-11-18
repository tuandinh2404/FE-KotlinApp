package com.example.chumm.core.utils

import android.app.Activity
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.time.LocalTime
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf


@Composable
fun DynamicStaturBar() {
    val context = LocalContext.current
    val window = (context as Activity).window
    var isDayTime by remember { mutableStateOf(LocalTime.now().hour in 6..17) }



    LaunchedEffect(Unit) {
        while (true) {
            isDayTime = LocalTime.now().hour in 6..17
            delay(60_000)

        }
    }

    SideEffect {
        Log.d("DynamicStatusBar", "SideEffect running. isDayTime = $isDayTime") // THÊM LOG
        if (isDayTime) {
            Log.d("DynamicStatusBar", "Setting DAY colors: StatusBar=WHITE, NavBar=WHITE, LightIcons=TRUE") // THÊM LOG
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowInsetsControllerCompat(window, window.decorView)
                .isAppearanceLightStatusBars = true
        } else {
            Log.d("DynamicStatusBar", "Setting NIGHT colors: StatusBar=BLACK, NavBar=BLACK, LightIcons=FALSE")
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowInsetsControllerCompat(window, window.decorView)
                .isAppearanceLightStatusBars = false
        }
    }
}
