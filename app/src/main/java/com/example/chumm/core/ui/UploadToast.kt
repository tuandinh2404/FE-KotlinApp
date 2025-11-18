package com.example.chumm.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.chumm.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadToast(

) {
    val visible by UploadToastState.isVisible.collectAsState()
    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if (isDay) Color.White else Color.Black
    val itemColor = if (isDay) Color.Black else Color.White
    val toast = if (isDay) Color(0xFFf8f8f8) else Color(0xFF2c2c2c)

    LaunchedEffect(visible) {
        if (visible) {
            delay(3000)
            UploadToastState.hide()
        }
    }


    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 40.dp)
        ,
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { -it }
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { -it }
            ) + fadeOut(),


            ) {
            Box(
                Modifier
                    .fillMaxWidth(0.9f)
                    .height(70.dp)
                    .shadow(
                        10.dp,
                        RoundedCornerShape(10.dp),
                        ambientColor = Color(0xFFdbdbdb),
                        spotColor = Color(0xFFbbbbbb)
                    )
                    .background(toast, RoundedCornerShape(10.dp))
            ) {
                Row(
                    Modifier
                        .fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Absolute.spacedBy(10.dp)
                ) {
                    Box(
                        Modifier
                            .padding(start = 20.dp)
                            .clip(CircleShape)

                    ) {
                        Icon(
                            painter = painterResource(R.drawable.success),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp),
                            tint = itemColor

                        )
                    }
                    Text(
                        text = "Đăng thành công",
                        fontSize = 15.sp,
                        color = itemColor
                    )

                }

            }
        }
    }
}

object UploadToastState {
    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    fun showSuccess() {
        _isVisible.value = true
    }

    fun hide() {
        _isVisible.value = false
    }
}