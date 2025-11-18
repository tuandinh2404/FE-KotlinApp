package com.example.chumm.features.auth.ui

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.chumm.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.hilt.navigation.compose.hiltViewModel
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Bold
import com.adamglin.phosphoricons.bold.ArrowLeft
import com.adamglin.phosphoricons.bold.EnvelopeSimple
import com.adamglin.phosphoricons.bold.Eye
import com.adamglin.phosphoricons.bold.EyeClosed
import com.adamglin.phosphoricons.bold.Lock
import com.adamglin.phosphoricons.bold.XCircle
import com.example.chumm.core.ui.LottieLoading
import com.example.chumm.features.auth.RegisterUiState
import com.example.chumm.features.auth.RegisterViewModel
import com.example.chumm.ui.theme.HidePass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext




@Composable
fun RegisterScreen(
    navController: NavController,
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var step by remember { mutableStateOf(1) }
    var Email by remember { mutableStateOf("") }
    var isEmailValid by remember { mutableStateOf(false) }
    var Password by remember { mutableStateOf("") }
    var isPasswordValid by remember { mutableStateOf(false) }
    var firstName by remember { mutableStateOf("") }
    var UID by remember { mutableStateOf("") }
    var isUidValid by remember { mutableStateOf(false) }
    val viewModel: RegisterViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    var isUidTyping by remember { mutableStateOf(false) }
    var isUidChecking by remember { mutableStateOf(false) }


    val isStep1Valid =  firstName.isNotEmpty()
    val isStep2Valid = isUidValid && !isUidTyping && !isUidChecking
    val isStep3Valid =  isEmailValid && isPasswordValid

    val isButtonEnabled = when (step) {
        1 -> isStep1Valid
        2 -> isStep2Valid
        3 -> isStep3Valid
        else -> false
    }
    val interactionSource = remember { MutableInteractionSource() }
    val presend by interactionSource.collectIsPressedAsState()
    val width by animateDpAsState(targetValue =  if (presend) 366.dp else 370.dp)
    val height by animateDpAsState(targetValue =  if (presend) 63.dp else 65.dp)
    val alpha by animateFloatAsState(targetValue = if (presend) 0.9f else 1f)

    val nameFocusRequester = remember { FocusRequester() }
    val uidFocusRequester = remember { FocusRequester() }
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(step) {
        delay(300)
        withContext(Dispatchers.Main) {
            when (step) {
                1 -> nameFocusRequester.requestFocus()
                2 -> uidFocusRequester.requestFocus()
                3 -> emailFocusRequester.requestFocus()
            }
            keyboardController?.show()
        }
    }


    LaunchedEffect(uiState) {
        if (uiState is RegisterUiState.Success) {
            focusManager.clearFocus()
            keyboardController?.hide()
            onRegisterSuccess()
        }
    }

    val animatedColor by animateColorAsState(
        targetValue = Color(0xFF003f9a),
        animationSpec = tween(durationMillis = 500),
        label  = "buttonColorAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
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
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,

            )
        {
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
                if(step == 1) {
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
            Spacer(
                modifier = Modifier
                    .height(50.dp)
            )

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(){ fullWidth -> fullWidth } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(){ fullWidth -> -fullWidth } + fadeOut(tween(300)))
                    } else {
                        (slideInHorizontally{ fullWidth -> -fullWidth } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally{ fullWidth -> fullWidth } + fadeOut(tween(300)))
                    }
                },
                label = "StepTransition",
                modifier = Modifier
                    .padding(
                        top = 40.dp
                    )
            ) { currentStep ->
                when (currentStep) {
                    1 -> CreateNameAccount(
                        firstname = firstName,
                        onFirstNameChange = { firstName = it },
                        onNextStep = {
                            if(isStep1Valid) step++
                        },
                        passwordFocusRequester = nameFocusRequester
                    )

                    2 -> CreateUIDAccount(
                        uid = UID,
                        onUidChange = {
                            UID = it
                            viewModel.resetUidExists()
                        },
                        onisUidValidChange = {isUidValid = it},
                        onisTypingChange = { isUidTyping = it },
                        onisCheckingChange = { isUidChecking = it },
                        onNextStep = {
                            if(isStep2Valid) step ++
                        },
                        passwordFocusRequester = uidFocusRequester

                    )
                    3 -> CreateEmailAccount(
                        email = Email,
                        password = Password,
                        onEmailChange = {
                            Email = it
                            viewModel.resetEmailExists()
                        },
                        onPasswordChange = { Password = it },
                        onisEmailValidChange = { isEmailValid = it },
                        onisPasswordValid = { isPasswordValid = it },
                        onNextStep = {
                            if (isStep3Valid) {
                                viewModel.register(Email, Password, firstName, UID)
                            }
                        },
                        EmailFocusRequester = emailFocusRequester,
                        PasswordFocusRequester = passwordFocusRequester,


                    )



                }

            }
            Spacer(
                modifier = Modifier
                    .height(40.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                ,
                contentAlignment = Alignment.Center
            )
            {

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        if (step < 3) {
                            step++
                        } else if(isStep3Valid) {
                            viewModel.register(Email,Password,firstName,UID)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = animatedColor,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF003f9a).copy(alpha = 0.4f)
                    ),
                    interactionSource = interactionSource,
                    enabled = isButtonEnabled,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .width(width)
                        .height(height)
                        .alpha(alpha)
                )
                {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                        ,
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    )
                    {
                        if (uiState is RegisterUiState.Loading) {
                            LottieLoading(modifier = Modifier.size(60.dp))
                        } else {
                            Text(
                                text = if (step < 3) "Tiếp tục" else "Tạo tài khoản",
                                fontSize = 20.sp,
                                color = Color.White,
                                fontFamily = FontFamily(
                                    Font(R.font.nunito_bold)
                                ),
                            )
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun CreateEmailAccount(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange:(String) -> Unit,
    onisEmailValidChange:(Boolean) -> Unit,
    onisPasswordValid: (Boolean) -> Unit,
    onNextStep: () -> Unit,
    EmailFocusRequester : FocusRequester,
    PasswordFocusRequester: FocusRequester
) {

    var isTyping by remember { mutableStateOf(true) }
    var isChecking by remember { mutableStateOf(true) }
    var isEmail by remember { mutableStateOf(true) }
    var wasValidOnce by remember { mutableStateOf(false) }


    val viewModel: RegisterViewModel = hiltViewModel()
    val emailExists by viewModel.emailExists.collectAsState()




    rememberEmailValidation(email, emailExists) { emailValid, typing, checking ->
        isEmail = emailValid
        isTyping = typing
        isChecking = checking
        onisEmailValidChange(emailValid)

        wasValidOnce = emailValid && !typing && !checking && emailExists == false
    }

    Column(
        modifier = Modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
            ,
            contentAlignment = Alignment.Center

        )
        {
            Text(
                text = ("Tạo tài khoản"),
                color = Color.White,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily(
                    Font(R.font.oswald_bold)
                ),
            )
        }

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
            @OptIn(ExperimentalMaterial3Api::class)
            TextField(
                modifier = Modifier
                    .width(380.dp)
                    .focusRequester(EmailFocusRequester)
                ,
                value = email,
                onValueChange = { onEmailChange(it) },
                placeholder = {
                    Text(
                        text = "Nhập email của bạn",
                        fontSize = 18.sp,
                        fontWeight = FontWeight(600),
                        fontFamily = FontFamily(
                            Font(R.font.nunito_bold)
                        ),
                        color = Color(0xFFB18C9F)
                    )

                },
                leadingIcon = {
                    Icon(
                        imageVector = PhosphorIcons.Bold.EnvelopeSimple,
                        contentDescription = null,
                        modifier = Modifier
                            .size(30.dp),
                        tint = Color(0xFF8B6F7B)
                    )
                },
                textStyle = TextStyle(
                    fontSize = 19.sp,
                    fontWeight = FontWeight(600),
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    color = Color(0xFF3C2C33),
                    textDecoration = TextDecoration.None

                ),
                trailingIcon = {
                    if(email.isNotEmpty()) {
                        IconButton(
                            onClick = {onEmailChange("")}
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Bold.XCircle,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        if (isEmail) PasswordFocusRequester.requestFocus()
                    }
                ),
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFFFFF0F5),
                    unfocusedContainerColor = Color(0xFFFFF0F5),
                    errorContainerColor = Color(0xFFFFF0F5),
                    cursorColor = Color(0xFFC57395)


                ),
                singleLine = true,
                isError = email.isNotEmpty() && !isTyping && !isChecking && !isEmail


            )
        }
        AnimatedVisibility(
            visible = email.isNotEmpty() && !isTyping && !isChecking && emailExists != null,

            modifier = Modifier
                .padding(start = 20.dp, top = 5.dp)
        ) {
            val message = if (emailExists == true) {
                "Email này đã tồn tại rồi :<"
            } else {
                "Có thể sử dụng Email này"
            }
            val color = if (emailExists == true) Color.Red else Color.Green

            Text(
                text = message,
                fontSize = 15.sp,
                color = color
            )
        }
        Spacer(
            modifier = Modifier
                .height(20.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
            ,
            contentAlignment = Alignment.Center
        )
        {
            CreatePasswordAccount(
                password = password,
                onPasswordChange = onPasswordChange,
                onisPasswordValid = onisPasswordValid,
                onNextStep = onNextStep,
                focusRequester = PasswordFocusRequester
            )
        }
    }
}

@Composable
fun rememberEmailValidation(
    email: String,
    emailExists: Boolean?,
    onValidationResult: (Boolean, Boolean, Boolean) -> Unit
) {
    val viewModel: RegisterViewModel = hiltViewModel()

    var isTyping by remember { mutableStateOf(true) }
    var isChecking by remember { mutableStateOf(true) }
    var isEmail by remember { mutableStateOf(true) }

    LaunchedEffect(email) {
        if (email.isNotEmpty()) {
            isEmail = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(email)
            isTyping = true
            isChecking = true
            onValidationResult(false, isTyping, isChecking)
            delay(800)
            isTyping = false

            if(isEmail) {
                viewModel.checkEmail(email)
            } else {
                onValidationResult(false, false,false)
            }
        } else {
            isEmail = false
            isChecking = false
            isTyping = false
            onValidationResult(false,false,false)
        }
    }
    LaunchedEffect(emailExists) {
        if (emailExists != null && isEmail) {
            isChecking = false
            onValidationResult(emailExists == false, false, false)
        }
    }

}



@Composable
fun CreatePasswordAccount(
    password: String,
    onPasswordChange: (String) -> Unit,
    onisPasswordValid:(Boolean) -> Unit,
    onNextStep: () -> Unit,
    focusRequester : FocusRequester
) {
    var passwordvisible by remember { mutableStateOf(false) }
    val icon = if(passwordvisible) PhosphorIcons.Bold.Eye else PhosphorIcons.Bold.EyeClosed
    var isFocused by remember { mutableStateOf(false) }

    Column (
        modifier = Modifier
            .fillMaxWidth()
        ,

        )
    {
        Box(
            modifier =Modifier
                .fillMaxWidth()
            ,

            contentAlignment = Alignment.Center
        )
        {
            @OptIn(ExperimentalMaterial3Api::class)
            TextField(
                value = password,
                singleLine = true,
                onValueChange = {
                    onPasswordChange(it)
                    onisPasswordValid(it.length >= 8)
                },
                placeholder = {
                    Text(
                        text = "Nhập mật khẩu của bạn",
                        fontSize = 18.sp,
                        fontFamily = FontFamily(
                            Font(R.font.nunito_bold)
                        ),
                        color = Color(0xFFB18C9F)
                    ) },
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    color = Color(0xFF3C2C33)
                ),
                shape = RoundedCornerShape(15.dp),
                colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFFFFF0F5),
                    unfocusedContainerColor = Color(0xFFFFF0F5),
                    disabledIndicatorColor = Color.Transparent,
                    errorPlaceholderColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFFC57395),
                    errorContainerColor = Color(0xFFFFF0F5)
                ),
                isError = password.isNotEmpty() ,
                visualTransformation =  if (passwordvisible) VisualTransformation.None else HidePass(),
                leadingIcon = {
                    Icon(
                        imageVector = PhosphorIcons.Bold.Lock,
                        contentDescription = null,
                        modifier = Modifier
                            .size(30.dp),
                        tint = Color(0xFF8B6F7B)                )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {passwordvisible = !passwordvisible}
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(25 .dp),
                            tint = Color.Black
                        )
                    }
                },

                modifier = Modifier
                    .width(380.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        isFocused =focusState.isFocused
                    }
                ,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Password
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (password.length >= 8) {
                            onNextStep()
                        }
                    }
                ),
            )
        }
        AnimatedVisibility(
            visible = password.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(100)),
            modifier = Modifier
                .padding(
                    top = 10.dp,
                    start = 20.dp
                )
        )
        {
            Text(
                text = "Mat khau phai 8 ki tu",
                color = Color.Black
            )
        }
    }
}

@Composable
fun CreateNameAccount(
    firstname : String,
    onFirstNameChange : (String) -> Unit,
    onNextStep: () -> Unit,
    maxFontSize: Float = 30f,
    minFontSize: Float = 16f,
    passwordFocusRequester : FocusRequester
) {
    val fontSize = when {
        firstname.length <= 10 -> maxFontSize
        firstname.length <= 18 -> maxFontSize * 0.8f
        firstname.length <= 26 -> maxFontSize * 0.6f
        else -> minFontSize
    }
    val animatedFontSize by animateFloatAsState(
        targetValue = fontSize,
        animationSpec = tween(durationMillis = 300)
    )

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center

        )
        {
            Text(
                text = ("Tên hiện thị của bạn?"),
                color = Color.White,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily(
                    Font(R.font.oswald_bold)
                ),
            )
        }

        Spacer(
            modifier = Modifier
                .height(30.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
            ,
            contentAlignment = Alignment.Center
        )
        {
            @OptIn(ExperimentalMaterial3Api::class)
            TextField(
                modifier = Modifier
                    .width(300.dp)
                    .height(70.dp)
                    .focusRequester(passwordFocusRequester)
                    .border(
                        width = 2.dp,
                        color = Color.White.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(20.dp)
                    )
                ,
                value = firstname,
                onValueChange = { onFirstNameChange(it) },
                placeholder = {
                    Text(
                        text = "Tên",
                        fontSize = 30.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                        ,
                        color = Color.Black.copy(alpha = 0.2f),
                        fontFamily = FontFamily(
                            Font(R.font.nunito_bold)
                        ),


                        ) },
                textStyle = TextStyle(
                    fontSize = animatedFontSize.sp,
                    fontWeight = FontWeight(600),
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    textDecoration = TextDecoration.None
                ),
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFF625f67),
                    unfocusedContainerColor = Color(0xFF625f67),
                    cursorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onNextStep()
                    }
                )
            )
        }
        Spacer(
            modifier = Modifier
                .width(20.dp)
        )
    }
}

@Composable
fun CreateUIDAccount(
    uid: String,
    onUidChange: (String) -> Unit,
    onNextStep: () -> Unit,
    onisUidValidChange: (Boolean) -> Unit,
    onisTypingChange: (Boolean) -> Unit,
    onisCheckingChange: (Boolean) -> Unit,
    passwordFocusRequester : FocusRequester

) {
    var isTyping by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    var isUid by remember { mutableStateOf(false) }
    var wasValidOnce by remember { mutableStateOf(false) }
    var showShortUidError by remember { mutableStateOf(false) }





    val viewModel: RegisterViewModel = hiltViewModel()
    val uidExists by viewModel.uidExists.collectAsState()

    rememberUidValidation(uid, uidExists) { uidvalid, typing, checking ->
        isUid = uidvalid
        isTyping = typing
        isChecking = checking
        onisUidValidChange(uidvalid)
        onisTypingChange(typing)
        onisCheckingChange(checking)

        wasValidOnce = uidvalid && !typing && !checking && uidExists == false
    }
    LaunchedEffect(uid) {
        if(uid.length in 1..3) {
            showShortUidError = false
            delay(800)
            if(uid.length < 4) {
                showShortUidError = true
            }
        } else {
            showShortUidError = false
        }
    }

    Column(
        modifier = Modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center

        )
        {
            Text(
                text = ("Tạo cho mình UID để mọi người có thể tìm kiếm dễ hơn nhé! "),
                color = Color.White,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily(
                    Font(R.font.oswald_bold)
                ),
                modifier = Modifier
                    .width(370.dp)
            )
        }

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
            @OptIn(ExperimentalMaterial3Api::class)
            TextField(
                value = uid,
                onValueChange = { input ->
                    val filteret = input
                        .filter { it.isLetterOrDigit() || it == '_' || it == '.' }
                        .take(20)
                    if (filteret.isEmpty() || filteret.first().isLetter()) {
                        isTyping = true
                        onUidChange(filteret)
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .width(300.dp)
                    .height(70.dp)
                    .focusRequester(passwordFocusRequester)
                    .border(
                        width = 2.dp,
                        color = when {
                            uid.isEmpty() -> Color.White.copy(alpha = 0.5f)
                            isTyping -> Color.White.copy(alpha = 0.5f)
                            !isUid -> Color.Red.copy(alpha = 0.5f) // Sai sau khi nhập xong
                            else -> Color.White.copy(alpha = 0.5f)
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                ,
                placeholder = {
                    Text(
                        text = "UID",
                        color = Color.Black.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontSize = 30.sp,
                        fontFamily = FontFamily(
                            Font(R.font.vippro_semibold)
                        ),
                    ) },
                textStyle = TextStyle(
                    textAlign = TextAlign.Center,
                    fontSize = 30.sp,
                    fontFamily = FontFamily(
                        Font(R.font.nunito_bold)
                    ),
                    color = Color.White,
                    textDecoration = TextDecoration.None
                ),
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFF625f67),
                    unfocusedContainerColor = Color(0xFF625f67),
                    disabledContainerColor = Color.Transparent,
                    cursorColor = Color.Transparent,
                    errorContainerColor = Color(0xFF625f67),
                    errorCursorColor = Color.Transparent
                ),

                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onNextStep()
                    }
                ),
                isError =  uid.isEmpty() &&  !isTyping && !isChecking && !isUid,
            )
        }
        Spacer(
            modifier = Modifier
                .height(20.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
            ,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = showShortUidError|| (!isTyping && !isChecking) ,
                enter = fadeIn(),
                exit = fadeOut()

            )
            {
                val message = when {

                    uid.isEmpty() -> "Giúp bạn bè dễ tìm thấy bạn"

                    showShortUidError ->"Phải có ít nhất 4 kí tự"

                    uidExists == false -> "Có thể sử dụng Uid này"

                    uidExists == true -> "Ôi! Uid này đã được sử dụng rồi:("



                    else -> null
                }
                message?.let {
                    Text(
                        text = it,
                        fontSize = 15.sp,
                        color = when {
                            it.contains("Giúp bạn bè dễ tìm thấy bạn") -> Color.Gray
                            it.contains("Phải có ít nhất 4 kí tự") || it.contains("Ôi! Uid này đã được sử dụng rồi:(") -> Color.Red
                            else -> Color.Green
                        }
                    )
                }
            }

        }
    }
}

@Composable
fun rememberUidValidation(
    uid: String,
    uidExists: Boolean?,
    onValidationResult: (isUid: Boolean, isTyping: Boolean, isChecking: Boolean) -> Unit
) {
    val viewModel: RegisterViewModel = hiltViewModel()
    var isTyping by remember { mutableStateOf(true) }
    var isChecking by remember { mutableStateOf(true) }
    var isUid by remember { mutableStateOf(false) }


    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            isTyping = true
            isChecking = true
            onValidationResult(isUid, isTyping, isChecking)
            isUid = Regex("^[a-zA-Z][a-zA-Z0-9_.]{3,19}$").matches(uid)
            isTyping = false

            delay(800)



            if(isUid) {
                Log.d("RegisterScreen", "Checking UID: $uid")
                viewModel.checkUid(uid)
            } else {
                isChecking = false
                onValidationResult(false,false, false)
            }

        } else {
            isUid =false
            isTyping = false
            isChecking = false
            onValidationResult(false, false, false)
        }
    }

    LaunchedEffect(uidExists) {
        if (uidExists != null && isUid) {
            isChecking = false
            onValidationResult(uidExists == false, false, false)
        }
    }
}
