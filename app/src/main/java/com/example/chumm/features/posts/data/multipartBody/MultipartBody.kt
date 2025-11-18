package com.example.chumm.features.posts.data.multipartBody

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

fun uriMultipart(context: Context, uri: Uri): MultipartBody.Part {
    val context = context.contentResolver
    val type = context.getType(uri) ?: "application/octet-stream"
    val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(type)
    val inputStream = context.openInputStream(uri)!!
    val bytes = inputStream.readBytes()
    val requestBody = bytes.toRequestBody(type.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(
        "media",
        "upload.$extension",
        requestBody)
}