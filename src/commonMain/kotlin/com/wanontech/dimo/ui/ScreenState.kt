package com.wanontech.dimo.ui

sealed class ScreenState {
  data object Landing : ScreenState()

  data object Home : ScreenState()

  data object History : ScreenState()
}
