package com.example.chumm.features.auth.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.chumm.R


@Composable
fun OpenningScreen(
    navController: NavController,
    onLogin: () -> Unit,
    onRegister: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)

    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                    ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(
                modifier = Modifier
                    .height(100.dp)
            )
            Box(
                modifier = Modifier
                    .size(200.dp)
                ,
                contentAlignment = Alignment.Center
            )
            {

            }


            Spacer(
                modifier = Modifier
                    .weight(1f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(
                        topStart = 70.dp,
                        topEnd = 70.dp
                    )
                    )
                    .background(Color.Black)
                ,
            )
            {

                Column {
                    Spacer(
                        modifier = Modifier
                            .height(50.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                        ,
                        contentAlignment = Alignment.Center
                    )
                    {
                        Column {


                            ButtonRegister(onRegister = onRegister)

                            Spacer(
                                modifier = Modifier
                                    .height(50.dp)
                            )


                        }
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(bottom = 30.dp)
                .align(Alignment.BottomStart),
            contentAlignment = Alignment.Center
        ) {
            Row(
                Modifier
                    .fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bạn đã có tài khoản?  ",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
                ButtonLogin(onLogin = onLogin)
            }

        }
    }
}


@Composable
fun ButtonRegister(
    onRegister: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val presend by interactionSource.collectIsPressedAsState()
    val width by animateDpAsState(targetValue =  if (presend) 345.dp else 350.dp)
    val height by animateDpAsState(targetValue =  if (presend) 58.dp else 60.dp)
    val alpha by animateDpAsState(targetValue = if(presend) 0.9.dp else 1.dp)

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .alpha(if(presend) 0.9f else 1f)
            .clickable(
                indication = null,
                interactionSource =remember { MutableInteractionSource() }
            ) {
                onRegister()
            }
            .background(Color.Blue)
            ,
        contentAlignment = Alignment.Center
    ) {
            Text(
                text = "Bắt đầu",
                fontSize = 30.sp,
                fontFamily = FontFamily(
                    Font(R.font.oswald_bold)
                ),
                color = Color.White
            )
    }
}
@Composable
fun ButtonLogin(
    onLogin: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val presend by interactionSource.collectIsPressedAsState()
    val width by animateDpAsState(targetValue =  if (presend) 345.dp else 350.dp)
    val height by animateDpAsState(targetValue =  if (presend) 58.dp else 60.dp)
    val alpha by animateDpAsState(targetValue = if (presend) 0.8.dp else 1.dp)
    Box(
        modifier = Modifier
            .clickable(
                indication = null,
                interactionSource =remember { MutableInteractionSource() }
            ) {
                onLogin()
            }
        ,
        contentAlignment = Alignment.Center
    ) {
                Text(
                    text = "Đăng nhập",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    textAlign = TextAlign.Center,
                    )
    }
}


