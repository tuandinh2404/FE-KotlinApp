package com.example.chumm.features.camera.ui

import android.view.View
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume


suspend fun View.awaitAttached() = suspendCancellableCoroutine<Unit> {cont ->
    if(isAttachedToWindow) {
        cont.resume(Unit)
        return@suspendCancellableCoroutine
    }
    val listener = object : View.OnAttachStateChangeListener  {
        override fun onViewAttachedToWindow(v: View) {
            v.removeOnAttachStateChangeListener(this)
            if(cont.isActive) cont.resume(Unit)
        }
        override fun onViewDetachedFromWindow(v: View) {}
    }
    addOnAttachStateChangeListener(listener)
    cont.invokeOnCancellation { removeOnAttachStateChangeListener(listener) }
}