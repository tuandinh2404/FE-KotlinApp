package com.example.chumm.core.utils

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import java.time.*
import java.time.format.DateTimeFormatter

@Composable
fun FormatTimeRealTime(createdAtString:String): String {
    var timeAgo by remember { mutableStateOf(FormatTimeAgo(createdAtString)) }

    LaunchedEffect(Unit) {
        while(true) {
            timeAgo = FormatTimeAgo(createdAtString)
            delay(60_000L)
        }
    }
    return timeAgo

}
fun FormatTimeAgo(createdAtString:String): String {
    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm:ss.SSS")
        val createdAt = Instant.parse(createdAtString)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()

        val now = LocalDateTime.now()
        val duration = Duration.between(createdAt, now)
        var seconds = duration.seconds
        if(seconds < 0) seconds = 0

        when{
            seconds < 60 -> "vài giây"
            seconds < 3600 -> "· ${seconds / 60} phút"
            seconds < 86400 -> "· ${seconds / 3600} giờ"
            seconds < 604800 -> "· ${seconds / 86400} ngày"
            else -> createdAt.format(DateTimeFormatter.ofPattern("· dd/MM/yy"))
        }
    } catch ( e:Exception) {
        createdAtString
    }
}