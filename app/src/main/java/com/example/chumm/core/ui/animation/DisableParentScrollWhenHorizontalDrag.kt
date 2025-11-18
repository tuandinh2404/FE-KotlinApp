package com.example.chumm.core.ui.animation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

fun Modifier.smartHorizontalScrollPriority(
    thereshold: Float = 30f
): Modifier = composed {
    var totalDragX by remember { mutableStateOf(0f) }
    var totalDragY by remember { mutableStateOf(0f) }
    var isDecided by remember { mutableStateOf(false) }
    var isHorizontalScrool by remember { mutableStateOf(false) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if(source == NestedScrollSource.Drag && !isDecided) {
                    totalDragX += abs(available.x)
                    totalDragY += abs(available.y)

                    if(totalDragX > thereshold || totalDragY > thereshold) {
                        isDecided = true
                        isHorizontalScrool = totalDragX > totalDragY
                    }
                }

                return if(isDecided && isHorizontalScrool) {
                    Offset(0f, available.y)
                } else {
                    Offset.Zero
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if(source == NestedScrollSource.Fling || available == Offset.Zero) {
                    totalDragX = 0f
                    totalDragY = 0f
                    isDecided = false
                    isHorizontalScrool = false
                }
                return Offset.Zero
            }
        }
    }

    this.nestedScroll(nestedScrollConnection)
}

fun Modifier.ultraSensitiveHorizontalPriority(): Modifier = composed {
    var direction by remember { mutableStateOf<Boolean?>(null) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.Drag && direction == null) {
                    direction = abs(available.x) > abs(available.y)
                }

                return if (direction == true) {
                    Offset(0f, available.y)
                } else {
                    Offset.Zero
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.Drag) {
                    direction = null
                }
                return Offset.Zero
            }
        }
    }

    this.nestedScroll(nestedScrollConnection)
}

fun Modifier.alwaysBlockVerticalWhenHorizontal(): Modifier = composed {
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                return if (abs(available.x) > 0.1f) {
                    Offset(0f, available.y)
                } else {
                    Offset.Zero
                }
            }
        }
    }

    this.nestedScroll(nestedScrollConnection)
}

enum class Dir { NONE, HORIZONTAL, VERTICAL }

@Stable
class ScrollDirectionLocker {
    var scrollDir by mutableStateOf(Dir.NONE)
    fun reset() { scrollDir = Dir.NONE }
}

@Composable
fun rememberScrollLocker(

): ScrollDirectionLocker = remember { ScrollDirectionLocker() }


fun blockVerticalWhenHorizontal(
    locker: ScrollDirectionLocker,
    threshold: Float = 0.1f
): NestedScrollConnection {

    return object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.Drag) return Offset.Zero
                val absX = abs(available.x)
                val absY = abs(available.y)
                if (locker.scrollDir == Dir.NONE) {
                    if (absX > absY || absX > threshold) {
                        locker.scrollDir = Dir.HORIZONTAL
                    } else if(absY > absX && absY > threshold) {
                        locker.scrollDir = Dir.VERTICAL
                    }
                }
                return when (locker.scrollDir) {
                    Dir.HORIZONTAL -> Offset(0f, available.y)
                    Dir.VERTICAL -> Offset(available.x, 0f)
                    else -> Offset.Zero
                }
            }
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                return Offset.Zero
            }
        }
}

fun Modifier.lockScrollDirection(
    threshold: Float = 0.5f
): Modifier = composed {
    var lockedDirection by remember { mutableStateOf<ScrollDirection?>(null) }

    val nestedScrollConnection = remember(threshold) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.Drag) {
                    // Quyết định hướng NGAY từ chuyển động đầu tiên
                    if (lockedDirection == null) {
                        val absX = abs(available.x)
                        val absY = abs(available.y)

                        if (absX > threshold || absY > threshold) {
                            lockedDirection = if (absX > absY) {
                                ScrollDirection.HORIZONTAL
                            } else {
                                ScrollDirection.VERTICAL
                            }
                        }
                    }

                    // CHẶN hướng còn lại dựa trên hướng đã khóa
                    return when (lockedDirection) {
                        ScrollDirection.HORIZONTAL -> Offset(0f, available.y) // Chặn dọc
                        ScrollDirection.VERTICAL -> Offset(available.x, 0f) // Chặn ngang
                        null -> Offset.Zero // Chưa quyết định
                    }
                }

                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                // Reset khi thả tay
                if (source != NestedScrollSource.Drag) {
                    lockedDirection = null
                }
                return Offset.Zero
            }
        }
    }

    this.nestedScroll(nestedScrollConnection)
}

enum class ScrollDirection {
    HORIZONTAL,
    VERTICAL
}

fun Modifier.ultraSensitiveHorizontalPagerPriority(): Modifier = lockScrollDirection(threshold = 5f)