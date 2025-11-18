package com.example.chumm.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Size

fun getMediaThumbnail(
    context: Context,
    uri: Uri,
    isVideo: Boolean
): Bitmap? {
    return try {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.contentResolver.loadThumbnail(uri, Size(300, 300), null)
        } else {
            if (isVideo) {
               val retriever = MediaMetadataRetriever()
               retriever.setDataSource(context, uri)
               val bmp = retriever.frameAtTime
               retriever.release()
               bmp
            } else {
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
        }
    } catch(e: Exception) {
        null
    }
}