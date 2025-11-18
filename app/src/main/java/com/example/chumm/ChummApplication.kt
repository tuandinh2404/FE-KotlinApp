package com.example.chumm

import android.app.Application
import androidx.camera.lifecycle.ProcessCameraProvider
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ChummApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ProcessCameraProvider.getInstance(this)
    }
}