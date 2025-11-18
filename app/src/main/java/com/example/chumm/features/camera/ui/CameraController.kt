package com.example.chumm.features.camera.ui

import android.content.Context
import androidx.camera.core.Camera
import android.util.Rational
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.ViewPort
import androidx.camera.core.impl.utils.executor.CameraXExecutors
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import android.util.Size
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resumeWithException
import android.hardware.camera2.CaptureRequest
import android.util.Range


object CameraController {
    private var cameraProvider: ProcessCameraProvider ?= null
    private var preview : Preview? = null
    private var imageCapture: ImageCapture ?=null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var camera: Camera? = null
    private var isInitializer = false
    private var currentSurfaceProviderView: PreviewView? = null


    fun getImageCapture(): ImageCapture? = imageCapture
    fun getVideoCapture(): VideoCapture<Recorder>? = videoCapture
    fun isInitializer():Boolean = isInitializer
    fun attachPreView(previewView: PreviewView) {
        if(currentSurfaceProviderView === previewView) {
            preview?.setSurfaceProvider(previewView.surfaceProvider)
            currentSurfaceProviderView = previewView
        }
    }
    fun detachPreview() {
        preview?.setSurfaceProvider(null)
    }
    fun getCamera(): Camera? = camera




    suspend fun startCamera(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        if(isInitializer) return

        val provider = ProcessCameraProvider.getInstance(context).await(context)
        cameraProvider = provider
        bindUseCases(provider,lifecycleOwner,previewView)
        isInitializer = true
    }

    private var currentCameraSelector: CameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

    private fun bindUseCases(
        provider: ProcessCameraProvider,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView

    ) {
        provider.unbindAll()

        val rotation = previewView.display.rotation

        val previewBuilder = Preview.Builder()
            .setTargetResolution(Size(1920, 1080))
            .setTargetRotation(rotation)

        val previewExt = Camera2Interop.Extender(previewBuilder)

        previewExt.setCaptureRequestOption(
            CaptureRequest.CONTROL_AE_MODE,
            CaptureRequest.CONTROL_AE_MODE_ON
        )
        // ép ISO cao hơn (1600 hoặc 800 tuỳ máy)
        previewExt.setCaptureRequestOption(
            CaptureRequest.SENSOR_SENSITIVITY,
            1600
        )
        // bù sáng +2 (nếu hỗ trợ)
        previewExt.setCaptureRequestOption(
            CaptureRequest.CONTROL_AE_EXPOSURE_COMPENSATION,
            2
        )

        val preview = previewBuilder.build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_ZERO_SHUTTER_LAG)
            .setFlashMode(ImageCapture.FLASH_MODE_OFF)
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .setTargetRotation(rotation)
            .build()


        val qualitySelector = QualitySelector.from(
            Quality.FHD,
            FallbackStrategy.higherQualityOrLowerThan(Quality.FHD)
        )

        val recorder = Recorder.Builder()
            .setExecutor(CameraXExecutors.ioExecutor())
            .setQualitySelector(qualitySelector)
            .setTargetVideoEncodingBitRate(20_000_000)
            .build()


        val videoCapture =VideoCapture.withOutput(recorder)




        val viewPort = ViewPort.Builder(Rational(3, 4), previewView.display.rotation)
            .build()

        val useCaseGroup = UseCaseGroup.Builder()
            .addUseCase(preview)
            .addUseCase(imageCapture)
            .addUseCase(videoCapture)
            .setViewPort(viewPort)
            .build()


        camera = provider.bindToLifecycle(
            lifecycleOwner,
            currentCameraSelector,
            useCaseGroup
        )

        CameraController.imageCapture = imageCapture
        CameraController.videoCapture = videoCapture
        CameraController.preview = preview

        setExposureMax()

    }
    fun stopCamera() {
        val provider = cameraProvider ?:return
        provider?.unbindAll()
        preview?.setSurfaceProvider(null)
        isInitializer = false
    }
    fun switchCamera(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        val provider = cameraProvider ?: return
        currentCameraSelector =
            if (currentCameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                CameraSelector.DEFAULT_FRONT_CAMERA
            else
                CameraSelector.DEFAULT_BACK_CAMERA

        bindUseCases(provider, lifecycleOwner, previewView)
    }

    fun setExposure(index: Int) {
        camera?.cameraControl?.setExposureCompensationIndex(index)
    }

    fun getExposureRange(): Range<Int>? {
        return camera?.cameraInfo?.exposureState?.exposureCompensationRange
    }

    fun setExposureMax() {
        val range = getExposureRange() ?: return
        setExposure(range.upper)
    }

    fun resetExposure() {
        setExposure(3)
    }

    fun setFlashMode(mode:Int) {
        imageCapture?.flashMode = mode
    }

//    fun enableBrightMode() {
//        setExposureMax()
//        camera?.cameraControl?.enableTorch(true)
//    }
}



suspend fun ListenableFuture<ProcessCameraProvider>.await(context: Context): ProcessCameraProvider = suspendCancellableCoroutine { cont ->
        addListener({
            try {
                cont.resume(get(), onCancellation = null)
            } catch (e: Exception) {
                cont.resumeWithException(e)
            }
        }, ContextCompat.getMainExecutor(context))
    }


