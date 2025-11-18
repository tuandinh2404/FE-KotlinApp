package com.example.chumm.features.camera.ui

import android.util.Log
import androidx.camera.core.Camera
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.lifecycle.asFlow
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@OptIn(ExperimentalFoundationApi::class)
fun Modifier.pinchZoomMax(camera: Camera): Modifier =
    this.zIndex(10f)
        .pointerInput(camera) {
    detectTransformGestures {_, _, zoomChange, _ ->
        val zs = camera.cameraInfo.zoomState.value ?: return@detectTransformGestures
        val current = zs.zoomRatio
        val minUi = max(1f, zs.minZoomRatio)
        val maxUi = min(5f, zs.maxZoomRatio)
        val target = (current * zoomChange).coerceIn(minUi, maxUi)
        Log.d("Pinch", "zoom=$zoomChange cur=$current -> $target")
        camera.cameraControl.setZoomRatio(target)
    }
}

@Composable
fun ZoomText(
    cam: Camera,
    maxUi: Float = 5f,
    modifier: Modifier = Modifier
) {
    var ratio by remember { mutableStateOf(1f) }

    LaunchedEffect (cam) {
        cam.cameraInfo.zoomState.asFlow().collectLatest { zs ->
            ratio = zs.zoomRatio.coerceIn(1f, maxUi)
        }
    }


        Text(
            text = String.format("%.1fx", ratio),
            color = Color.White,
        )

}
