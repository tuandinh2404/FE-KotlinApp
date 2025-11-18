@file:Suppress("MissingPermission", "OptInUsageError")
package com.example.chumm.features.camera.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Environment
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Bold
import androidx.camera.view.LifecycleCameraController
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.adamglin.phosphoricons.bold.ArrowsClockwise
import com.adamglin.phosphoricons.bold.Lightning
import com.example.chumm.features.auth.LogoutViewModel
import com.example.chumm.core.storage.TokenManager
import kotlinx.coroutines.launch
import java.time.LocalTime


private fun moviesDirSafe(context: Context): File {
    val base = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
    if (!base.exists()) base.mkdirs()
    return base
}

object CameraSession{
    var previewView:PreviewView? = null
    var imageCapture: ImageCapture? = null
    var videoCapture: VideoCapture<Recorder>? = null

    var freezeBitmap: Bitmap? = null
    var showFreeze: Boolean = false
}
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CameraPhoto(
    navController: NavController,
    modifier: Modifier = Modifier

) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val camera = remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recording: Recording? by remember { mutableStateOf(null) }
    var showCamera by remember { mutableStateOf(false) }
    var isPhotoProcessing by remember { mutableStateOf(false) }




    val tokenManager = remember { TokenManager(context) }
    val uid = remember { tokenManager.getUid() }
    val previewView = remember{
        CameraSession.previewView ?: PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FIT_CENTER
            CameraSession.previewView = this
            controller = controller

        }
    }
    val controller = remember { LifecycleCameraController(context) }

    var isCameraReady by remember { mutableStateOf(false) }
    val cornerShape = RoundedCornerShape(20.dp)


    val interactionSource = remember { MutableInteractionSource() }
    val presend by interactionSource.collectIsPressedAsState()
    val baseSize by animateDpAsState(
        targetValue = if (isRecording) 60.dp else 80.dp,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = 350f
        ),
        label = "baseSize"
    )
    val viewModel: LogoutViewModel = hiltViewModel()


    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        hasCameraPermission = granted[Manifest.permission.CAMERA] == true
    }

    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }


    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                )
            )
        }
    }
    LaunchedEffect(hasCameraPermission, previewView) {
        if (!hasCameraPermission ) return@LaunchedEffect
        if(!CameraController.isInitializer()) {
            CameraController.startCamera(context, lifecycleOwner, previewView)
        } else {
            previewView.post {
                CameraController.attachPreView(previewView)
            }
        }
        camera.value = CameraController.getCamera()

        CameraSession.imageCapture = CameraController.getImageCapture()
        CameraSession.videoCapture = CameraController.getVideoCapture()
        showCamera = true

        camera.value?.cameraControl?.setZoomRatio(1f)
    }

    if (hasCameraPermission) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    if(LocalTime.now().hour in 6..17) {
                        Color.White
                    } else {
                        Color.Black
                    }
                )
        )
        {
            Column()
            {

                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(80.dp)
                    ,
                    contentAlignment = Alignment.BottomCenter
                )
                {
                    Row {
                        Button(
                            onClick = { navController.popBackStack() }
                        ) { }
                        Text(
                            text = "DIARY",
                            fontSize = 30.sp,
                            color = Color.White
                        )
                    }
                }
                    Box(
                        modifier = modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .clip(cornerShape)


                    )
                    {
                        AndroidView(
                            factory = { previewView },
                            modifier = modifier
                                .matchParentSize()
                        )
                        Box(
                            modifier = modifier
                                .matchParentSize()
                                .let { mod -> camera.value?.let { cam -> mod.pinchZoomMax(cam) } ?: mod }
                        )
                        Button(
                            onClick = {},
                            modifier = modifier
                                .align(Alignment.TopStart)
                                .padding(
                                    top = 8.dp,
                                    start = 5.dp
                                )
                                .zIndex(1f),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent
                            )
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Bold.Lightning,
                                contentDescription = null,
                                modifier = modifier
                                    .size(30.dp),
                                tint = if(LocalTime.now().hour in 6..17) Color.Black else Color.White
                            )
                        }
                        camera.value?.let {cam->
                            Box(
                                modifier
                                    .fillMaxSize()
                                    .padding(
                                        bottom = 10.dp
                                    )
                                ,
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = modifier
                                        .size(35.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0x80000000))
                                    ,
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ZoomText(
                                        cam = cam,
                                        maxUi = 10f,
                                        modifier = Modifier
                                    )
                                }
                            }
                    }
                }
                Spacer(
                    modifier = Modifier
                        .height(40.dp)
                )


                //TakePhoto
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(100.dp)
                    ,
                    contentAlignment = Alignment.Center,
                    )
                {
                    Column {
                        Button(
                            onClick = {
                                CameraController.switchCamera(lifecycleOwner, previewView)
                                camera.value = CameraController.getCamera()
                                scope.launch {
                                    val newTarget = rotation.value + 180f
                                    rotation.animateTo(
                                        targetValue = newTarget,
                                        animationSpec = tween(durationMillis = 600)
                                    )
                                }

                            },
                            modifier = modifier
                                .size(50.dp)
                                .zIndex(20f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Bold.ArrowsClockwise,
                                contentDescription = null,
                                modifier = modifier
                                    .size(30.dp)
                                    .graphicsLayer {
                                        rotationZ = rotation.value
                                    },
                                tint = if(LocalTime.now().hour in 6..17) Color.Black else Color.White

                            )

                        }
                        Button(
                            onClick = {
                                viewModel.Logout {
                                    navController.navigate("OpenningScreen") {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        ) {
                            Text("dang xuat")

                        }
                    }
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth(),
//                        horizontalArrangement = Arrangement.Center
//
//                    ) {
//                        Button(
//                            onClick = { /* Trống vì ta dùng gesture phía dưới */ },
//                            shape = CircleShape,
//                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
//                            modifier = Modifier
//                                .size(baseSize)
//                                .pointerInput(Unit) {
//                                    detectTapGestures(
//                                        onPress = {
//                                            tryAwaitRelease()
//                                            if (isRecording) {
//                                                recording?.stop()
//                                            }
//                                        },
//                                        onTap = {
//                                            if (isRecording || isPhotoProcessing) return@detectTapGestures
//                                            val ic = CameraSession.imageCapture
//                                                ?: return@detectTapGestures
//
//                                            isPhotoProcessing = true
//                                            takePhoto(context, ic) { file ->
//                                                val encodedPath = URLEncoder.encode(
//                                                    file.absolutePath,
//                                                    StandardCharsets.UTF_8.toString()
//                                                )
//                                                navController.navigate("PreviewImage/$encodedPath")
//                                            }
//                                        },
//                                        onLongPress = {
//                                            if (isPhotoProcessing || isRecording) return@detectTapGestures
//                                            val vc = CameraSession.videoCapture
//                                                ?: return@detectTapGestures
//
//                                            isPhotoProcessing = true
//                                            isRecording = true
//                                            recording = startRecording(
//                                                context,
//                                                vc,
//                                                onVideoSaved = { file ->
//                                                    val encodedPath = URLEncoder.encode(
//                                                        file.absolutePath,
//                                                        StandardCharsets.UTF_8.toString()
//                                                    )
//                                                    navController.navigate("PreviewVideo/$encodedPath")
//                                                }
//                                            ) {
//                                                isRecording = false
//                                                recording = null
//                                            }
//                                        }
//                                    )
//                                }
//                                .pointerInput(isRecording) {
//                                    awaitPointerEventScope {
//                                        while (true) {
//                                            val event = awaitPointerEvent()
//                                            if (event.changes.any { it.changedToUp() } && isRecording) {
//                                                recording?.stop()
//                                                recording = null
//                                                isRecording = false
//                                            }
//                                        }
//                                    }
//                                }
//                        ) {}
//                    }
                }
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        )
        {
            Column {
                Text("Cần quyền camera để sử dụng tính năng này", color = Color.White)
                Button(
                    onClick = {
                    },
                ) {
                    Text(
                        text = "Nhan vao"
                    )
                }
            }
        }
    }
}



fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onPhotoSaved:(File) -> Unit
) {

    val pictureDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
    if(!pictureDir.exists()) pictureDir.mkdirs()

    val photoFile = File(pictureDir ,"IMG_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                Log.d("CameraX", "✅ Ảnh đã lưu: ${photoFile.absolutePath}")
                onPhotoSaved(photoFile)
            }
            override fun onError(exception: ImageCaptureException) {
                println("Lỗi chụp ảnh: ${exception.message}")
            }
        }
    )
}

fun startRecording(
    context: Context,
    videoCapture: VideoCapture<Recorder>,
    onVideoSaved:(File) -> Unit,
    onFinish: () -> Unit
) : Recording {
    val videoFile = File(moviesDirSafe(context), "VID_${System.currentTimeMillis()}.mp4")
    val outputOptions = FileOutputOptions.Builder(videoFile).build()

    val recording =videoCapture.output
        .prepareRecording(context, outputOptions)
        .start(ContextCompat.getMainExecutor(context)) { event ->
            when(event) {
                is VideoRecordEvent.Finalize -> {
                    val hasError = event.hasError()
                    val exists = videoFile.exists() && videoFile.length() > 0L
                    Log.d("CameraX", "Finalize. hasError=$hasError, exists=$exists, path=${videoFile.absolutePath}, err=${event.error}")
                    if(!hasError && exists ) {
                        onVideoSaved(videoFile)
                    }
                    onFinish()
                }
                is Error -> {
                    println("Lỗi quay video: ${event.cause?.message}")
                    onFinish()
                }
                else -> Unit
            }
        }
    return recording
}