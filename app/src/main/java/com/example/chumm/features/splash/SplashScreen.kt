package com.example.chumm.features.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.chumm.core.storage.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalTime
import com.example.chumm.R

@Composable
fun SplashScreen(
    navController: NavController
) {
    val context=LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color(0xFFf4f4f4) else Color(0xFF373737)

    LaunchedEffect(Unit) {
        delay(2000)
        val token = tokenManager.getAccessToken()
        withContext(Dispatchers.Main) {
            if (!token.isNullOrEmpty()) {
                navController.navigate("NavigationBuilder") {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            } else {
                navController.navigate("OpenningScreen") {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .padding(bottom = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.chumm_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(350.dp)
            )
        }
    }
}