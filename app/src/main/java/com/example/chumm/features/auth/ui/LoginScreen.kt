package com.example.chumm.Components.WelcomeScreen

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Bold
import com.adamglin.phosphoricons.bold.XCircle
import com.example.chumm.features.auth.LoginUiState
import com.example.chumm.features.auth.LoginViewModel
import com.example.chumm.ui.theme.HidePass
import com.example.chumm.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.style.TextAlign
import com.adamglin.phosphoricons.bold.ArrowLeft
import com.example.chumm.core.ui.LottieLoading
import com.example.chumm.core.utils.DynamicStaturBar


@Composable
fun LoginScreen(
    navController: NavController,
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var step  by remember{ mutableStateOf(1) }
    var Email by remember { mutableStateOf("") }
    var EmailValid by remember { mutableStateOf(false) }
    var Password by remember{ mutableStateOf("") }
    var isPasswordValid by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val presend by interactionSource.collectIsPressedAsState()
    val width by animateDpAsState(targetValue =  if (presend) 360.dp else 370.dp)
    val height by animateDpAsState(targetValue =  if (presend) 60.dp else 65.dp)

    val focusManager = LocalFocusManager.current
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val step1Valid = EmailValid
    val step2Valid = isPasswordValid

    val viewModel: LoginViewModel = hiltViewModel()
    val uiState by viewModel.uiLoginState.collectAsState()

    var step1Error by remember { mutableStateOf(false) }
    var step2Error by remember { mutableStateOf(false) }

    val isEnableButton = when(step) {
        1 -> step1Valid
        2 -> step2Valid
        else -> false
    }
    LaunchedEffect(uiState ) {
        if (uiState is LoginUiState.Success) {
            focusManager.clearFocus()
            keyboardController?.hide()
            onLoginSuccess()
        }
    }



    LaunchedEffect(step) {
        delay(300)
        withContext(Dispatchers.Main) {
            when(step) {
                1 -> emailFocusRequester.requestFocus()
                2 -> passwordFocusRequester.requestFocus()
            }
            keyboardController?.show()
        }
    }

    DynamicStaturBar()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Red)
            .clickable(
                indication = null,
                interactionSource  = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()
            }
            .padding(
                WindowInsets.statusBars
                    .add(WindowInsets.navigationBars)
                    .asPaddingValues()
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize()
            ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        top = 20.dp
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (step == 1) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onBack()
                        } else{
                            step--
                        }
                    }
            )
            {
                if (step == 1) {
                    Text(
                        text = "Hủy",
                        fontSize = 20.sp,
                        fontFamily = FontFamily(
                            Font(R.font.nunito_bold)
                        ),
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = PhosphorIcons.Bold.ArrowLeft,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }


            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally(){ fullWidth -> fullWidth }  togetherWith
                                slideOutHorizontally(){ fullWidth -> -fullWidth }
                    } else {
                        slideInHorizontally{ fullWidth -> -fullWidth }  togetherWith
                                slideOutHorizontally{ fullWidth -> fullWidth }
                    }
                },
                label = "StepTransition",
                modifier = Modifier
                    .padding(
                        top = 40.dp
                    )
            ) { currentStep ->
                when(currentStep) {
                    1 -> LoginEmail(
                        email = Email,
                        onEmailChange = { Email = it },
                        onIsEmailChange = { EmailValid = it },
                        EmailFocusRequester = emailFocusRequester,
                        uiState = uiState,
                        onNextStep = {
                            if(step1Valid) step++
                        }
                    )
                    2 -> LoginPassword(
                        password = Password,
                        onPasswordChange = {
                            Password = it
                        },
                        onIsPasswordChange = {
                            isPasswordValid = it
                        },

                        PasswordFocusRequester = passwordFocusRequester,
                        uiState = uiState,
                        onNextStep = {
                            if(step2Valid) {
                                viewModel.login(Email, Password)
                            }
                        },
                        step2Error = step2Error
                    )
                }
            }


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                ,
                contentAlignment = Alignment.Center

            ) {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        if(step < 2) {
                            step++
                        } else {
                            Log.d("UI", "Click đăng nhập")
                            viewModel.login(Email, Password)
                        }
                    },
                    modifier = Modifier
                        .width(width)
                        .height(height)
                    ,
                    enabled = isEnableButton,
                    interactionSource = interactionSource,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE6A4B4),
                        disabledContainerColor = Color(0xFFE6A4B4).copy(alpha = 0.6f)
                    ),

                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                        ,
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    )
                    {

                        if( uiState is LoginUiState.Loading) {
                            LottieLoading(modifier = Modifier.size(60.dp))

                        }
                            AnimatedVisibility(
                                visible = uiState !is LoginUiState.Loading,
                                enter = fadeIn(animationSpec = tween(200)),
                                exit = fadeOut(animationSpec = tween(500))
                            ) {
                            Text(
                                text = if(step <2) "Tiếp tục" else "Đăng Nhập",
                                fontSize = 25.sp,
                                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginEmail(
    email: String,
    onEmailChange: (String) -> Unit,
    onIsEmailChange: (Boolean) -> Unit,
    EmailFocusRequester : FocusRequester,
    uiState: LoginUiState,
    onNextStep: () -> Unit
) {

    val viewModel: LoginViewModel = hiltViewModel()
    val emailexists by viewModel.emailexistslogin.collectAsState()

    var isEmail by remember { mutableStateOf(false) }
    var isTyping by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    var wasValidOnce by remember { mutableStateOf(false) }

    rememberEmailValication(email) { emailValid, typingValid, checkingValid ->
        isEmail = emailValid
        isTyping = typingValid
        isChecking = checkingValid
        onIsEmailChange(emailValid)

        wasValidOnce = emailValid && !typingValid && !checkingValid

    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
            ,
            contentAlignment = Alignment.Center
        )
        {
            Text(
                text = "Chào mừng bạn đã quay trở lại!",
                fontSize = 35.sp,
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(
                    Font(R.font.vippro_semibold)
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
            )
        }
        Spacer(
            modifier = Modifier
                .height(50.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        )
        {
            @OptIn(ExperimentalMaterial3Api::class)
            TextField(
                modifier = Modifier
                    .width(350.dp)
                    .height(70.dp)
                    .focusRequester(EmailFocusRequester)
                    .border(
                        width = 2.dp,
                        color = when (uiState) {
                            is LoginUiState.Error -> Color.Red
                            else -> Color.White.copy(alpha = 0.5f)
                        },
                        shape = RoundedCornerShape(20)
                    )
                ,
                value = email,
                onValueChange = {
                    isTyping = true
                    onEmailChange(it)

                },
                colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFF625f67),
                    unfocusedContainerColor = Color(0xFF625f67),
                    errorContainerColor = Color(0xFF625f67),
                    cursorColor = Color(0xFFC57395),
                    errorCursorColor = Color(0xFFC57395)

                ),
                shape = RoundedCornerShape(20.dp),
                placeholder = {
                    Text(
                        text = "Email",
                        fontSize = 20.sp,
                        fontFamily = FontFamily(
                            Font(R.font.vippro_semibold)
                        ),
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                        ,
                    )
                },
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    color = Color.White
                ),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        onNextStep()
                    }
                ),
                singleLine = true,
                trailingIcon = {
                    if(email.isNotEmpty()) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = email.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            IconButton(
                                onClick = { onEmailChange("") }
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Bold.XCircle,
                                    contentDescription = null,
                                    tint = Color.Black
                                )
                            }
                        }
                    }
                },
                isError = email.isNotEmpty() && !isTyping && !isChecking && !isEmail
            )
        }
        Spacer(
            modifier = Modifier
                .height(20.dp)
        )



    }
}

@Composable
fun rememberEmailValication(
    email: String,
    onValidationResult: (Boolean, Boolean, Boolean) -> Unit
) {

    var isTyping by remember { mutableStateOf(true) }
    var isChecking by remember { mutableStateOf(true) }
    var isEmail by remember { mutableStateOf(true) }

    LaunchedEffect(email) {
        if(email.isEmpty()) {

            onValidationResult(false, false,false )



        } else {

            isEmail = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(email)
            onValidationResult(isEmail, false, false )
        }
    }
}


@Composable
fun LoginPassword(
    password: String,
    onPasswordChange: (String) -> Unit,
    onIsPasswordChange: (Boolean) -> Unit,
    onNextStep: () -> Unit,
    uiState: LoginUiState,
    PasswordFocusRequester: FocusRequester,
    step2Error: Boolean

) {

    var PasswordInvisible by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
            ,
            contentAlignment = Alignment.Center
        )
        {
            Text(
                text = "Nhập mật khẩu!",
                fontSize = 35.sp,
                fontWeight = FontWeight(800),
                fontFamily = FontFamily.Default,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(250.dp)


            )
        }
        Spacer(
            modifier = Modifier
                .height(50.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {


            @OptIn(ExperimentalMaterial3Api::class)
            TextField(
                modifier = Modifier
                    .width(350.dp)
                    .height(70.dp)
                    .focusRequester(PasswordFocusRequester)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    }
                    .border(
                        width = 2.dp,
                        color = when (uiState) {
                            is LoginUiState.Error -> Color.Red
                            else -> Color.White
                        },
                        shape = RoundedCornerShape(20)
                    )

                ,
                value = password,
                onValueChange = {
                    onPasswordChange(it)
                    onIsPasswordChange(it.isNotEmpty())
                },
                colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFF625f67),
                    unfocusedContainerColor = Color(0xFF625f67),
                    errorContainerColor = Color(0xFF625f67),
                    cursorColor = Color(0xFFC57395),
                    errorCursorColor = Color(0xFFC57395)
                ),
                visualTransformation = HidePass(),
                shape = RoundedCornerShape(20.dp),
                placeholder = {
                    Text(
                        text = "Mật khẩu",
                        fontSize = 20.sp,
                        fontFamily = FontFamily(
                            Font(R.font.nunito_bold)
                        ),
                        color = Color(0xFFC2B7D8)
                    )
                },
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    letterSpacing = 2.sp
                ),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Password
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onNextStep()
                    }
                ),
                singleLine = true
            )
        }
        Spacer(
            modifier = Modifier
                .height(20.dp)
        )
        Column (
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = password.isEmpty(),
            ) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Text(
                        text = "Bạn quên mật khẩu?"
                    )
                }
            }
        }
    }

}






