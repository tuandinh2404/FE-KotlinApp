package com.example.chumm.features.profile.ui.ChangeUsers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.chumm.R
import com.example.chumm.features.profile.ProfileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeBio(
    navController: NavController,
    sharedProfileViewModel: ProfileViewModel
) {
    val getBio by sharedProfileViewModel.userProfile.collectAsState()
    val isDay = LocalTime.now().hour in 6..17
    val backroundColor = if (isDay) Color.White else Color.Black
    val itemColor = if (isDay) Color.Black else Color.White
    val currentBio = getBio?.bio ?: ""
    var bio by remember { mutableStateOf(
        TextFieldValue(currentBio, TextRange(currentBio.length))) }
    var isSaving by remember { mutableStateOf(false) }
    val isChanged = bio.text != (getBio?.bio ?: "")


    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()


    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }


    Box(
        Modifier
            .fillMaxSize()
            .background(backroundColor)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()
            },
    ) {
        Column(
            Modifier.fillMaxSize()
        ) {
            TopAppBar(
                title = {},
                navigationIcon = {
                    Box(
                        Modifier
                            .padding(start = 10.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.left_back),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    focusManager.clearFocus()
                                    navController.navigateUp()
                                },
                            tint = itemColor
                        )
                    }
                },
                actions = {
                    if (isSaving) {
                        Box(
                            Modifier
                                .padding(end = 15.dp)
                        ) {
                            CircularProgressIndicator(
                                color = itemColor,
                                modifier = Modifier
                                    .size(20.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    } else {
                        Box(
                            Modifier
                                .padding(end = 15.dp)
                        ) {
                            Text(
                                text = "Lưu",
                                color = if (isChanged) itemColor else Color.Gray,
                                fontSize = 20.sp,
                                fontWeight = FontWeight(700),
                                modifier = Modifier
                                    .clickable(
                                        enabled = isChanged,
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        isSaving = true
                                        coroutineScope.launch {
                                            sharedProfileViewModel.updateProfile(bio = bio.text)
                                            delay(2200)
                                            navController.navigateUp()
                                            isSaving = false

                                        }

                                    }
                            )
                        }
                    }

                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if(isDay) Color.White else Color.Black,
                    scrolledContainerColor = if(isDay) Color.White else Color.Black
                )
            )

            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(15.dp),
                contentAlignment = Alignment.Center
            ) {
                val colorTextField = if(isDay) Color(0xFFf8f8f8) else Color(0xFF262626)
                TextField(
                    value = bio,
                    onValueChange = { newValue ->
                        bio = newValue
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight(700),
                        color = itemColor,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = TextFieldDefaults.textFieldColors(
                        containerColor = colorTextField,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                    ),
                    keyboardOptions = KeyboardOptions(
                        autoCorrect = false,
                        imeAction = ImeAction.Default

                    ),
                    keyboardActions = KeyboardActions.Default,
                    isError = false,
                )
            }
        }
    }
}
