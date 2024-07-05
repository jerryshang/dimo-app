package com.wanontech.dimo.ui

fun Int.toAlpha(): Float =
  when (this) {
    in 1..40 -> 0.2f
    in 41..70 -> 0.4f
    in 71..90 -> 0.6f
    in 91..Int.MAX_VALUE -> 1.0f
    else -> 0.1f
  }
