package com.example.chumm.features.profile.ui.MypostsTab.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chumm.R

@Composable
fun TabContext(
    context: String,
    itemColor: Color
) {
    if(context.isNotEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 7.dp)
        ) {
            var isExpanded by remember { mutableStateOf(false) }
            var textLayoutResult by remember {
                mutableStateOf<TextLayoutResult?>(
                    null
                )
            }

            Text(
                text = context,
                fontSize = 25.sp,
                color = itemColor,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .animateContentSize(
                        animationSpec = tween(150)
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        isExpanded = !isExpanded
                    }
            )

        }
    } else {
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
        )
    }
}