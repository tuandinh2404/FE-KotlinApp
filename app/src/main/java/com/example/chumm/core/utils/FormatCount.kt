package com.example.chumm.core.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun formatCount(count: Int): String {
    return when {
        count < 1_000 -> count.toString() // dưới 1000 giữ nguyên
        count < 10_000 -> {               // 1k đến 9k9 -> 1k5, 9k9
            val k = count / 1000
            val hundred = (count % 1000) / 100
            if (hundred == 0) "${k}k" else "${k}k$hundred"
        }
        count < 100_000 -> {              // 10k đến 99k -> 75,4k
            val value = count / 1000.0
            DecimalFormat("#,#", DecimalFormatSymbols(Locale.US)).format(value) + "k"
        }
        count < 1_000_000 -> {
            val value = (count + 500) / 1000
            "${value}k"
        }
        count < 10_000_000 -> {
            val value = count / 1_000_000
            val hundredK = (count % 1_000_000) / 100_000
            if(hundredK == 0) "${value}M" else "${value}M$hundredK"
        }
        else -> {
            val value = count / 1_000_000.0
            DecimalFormat("#,#", DecimalFormatSymbols(Locale.US)).format(value) + "M"
        }
    }
}