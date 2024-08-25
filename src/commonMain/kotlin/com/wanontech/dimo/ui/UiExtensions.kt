package com.wanontech.dimo.ui

fun Float.toAlpha(): Float =
  when (this) {
    in 1.0f..<40.0f -> 0.2f
    in 40.0f..<70.0f -> 0.4f
    in 70.0f..<90.0f -> 0.6f
    in 90.0f..Float.MAX_VALUE -> 1.0f
    else -> 0.1f
  }
