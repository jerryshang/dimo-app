@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui

import androidx.compose.ui.unit.dp

// remote dp
// dji pm430 (pro enterprise): 768 * 432
//

val topBarHeight = 48.dp
val targetIndicatorMaxHeight = 200.dp
val eventsPaneWidth = 280.dp
val targetIndicatorWidth = 280.dp

fun Int.toAlpha(): Float =
  when (this) {
    in 1..40 -> 0.2f
    in 41..70 -> 0.4f
    in 71..90 -> 0.6f
    in 91..Int.MAX_VALUE -> 1.0f
    else -> 0.1f
  }
