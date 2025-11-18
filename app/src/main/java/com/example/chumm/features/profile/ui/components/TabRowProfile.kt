package com.example.chumm.features.profile.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Tab
import androidx.compose.material3.TabPosition
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabRowProfile(
    tabRow: List<String>,
    pagerState: PagerState,
    itemTextColor: Color,
    backgroundColor: Color
) {
    val coroutineScope = rememberCoroutineScope()
    val selectedTabIndex = pagerState.currentPage
    val selectedTabIndexOffset = pagerState.currentPageOffsetFraction

    val fraction = selectedTabIndexOffset.coerceIn(-1f, 1f)

    val destiny = LocalDensity.current

    TabRow(
        selectedTabIndex = selectedTabIndex,
        contentColor = itemTextColor,
        containerColor = backgroundColor,
        indicator = { tab: List<TabPosition> ->
            val currentTab = tab.getOrNull(selectedTabIndex)
            val nextTab = tab.getOrNull(selectedTabIndex + if(fraction >= 0) 1 else -1)

            if (currentTab != null) {
                val currentLeft = currentTab.left
                val currentRight = currentTab.width
                val nextLeft = nextTab?.left ?: currentLeft
                val nextWidth = nextTab?.width ?: currentRight

                // Lerp returns a Dp because its inputs are Dp
                val indicatorLeft = lerp(currentLeft, nextLeft, abs(fraction))
                val indicatorWidth = lerp(currentRight, nextWidth, abs(fraction))

                 Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.BottomStart)
                            .offset(x = indicatorLeft)
                            .width(indicatorWidth)
                            .height(1.dp)
                            .background(
                                itemTextColor,
                                RoundedCornerShape(2.dp)
                            )
                    )

            }
        }
    ) {
        tabRow.forEachIndexed { index, title ->
            Tab(
                selected = selectedTabIndex == index,
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                },
                text = {
                    Text(
                        text = title,
                        color = if(selectedTabIndex == index) itemTextColor else Color.Gray,
                        fontSize= 19.sp
                    )
                }
            )
        }
    }
}