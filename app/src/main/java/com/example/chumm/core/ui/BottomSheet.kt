package com.example.chumm.core.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetShare(
    sheetStateShare: SheetState,
    onDismiss: () -> Unit,
    scrimColor: Color,
    isDay: Boolean
) {
    ModalBottomSheet(
        sheetState = sheetStateShare,
        onDismissRequest = {
            onDismiss
        },
        containerColor = if (isDay) Color(0xFFF5F5F5) else Color(0xFF262626),
        scrimColor = scrimColor,
        windowInsets = WindowInsets(0, 0, 0, 0)

    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(400.dp)
                .padding(WindowInsets.navigationBars.asPaddingValues())
        )
    }
}



