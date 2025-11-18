package com.example.chumm.ui.theme

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class HidePass : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val transformed = text.text

        val masked = buildString {
            for(i in transformed.indices) {
                if(i == transformed.length - 1) {
                    append(transformed[i])
                } else{
                    append("●")
                }
            }
        }
        return TransformedText(AnnotatedString(masked), OffsetMapping.Identity)
    }
}