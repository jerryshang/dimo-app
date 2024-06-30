package com.wanontech.dimo.ui

sealed class ScreenState {
  data object Landing : ScreenState()

  data object Home : ScreenState()

  data class History(
    val currentOnly: Boolean = true,
    // as popup when switch to detect mode
    val popup: Boolean = false,
  ) : ScreenState()
}
