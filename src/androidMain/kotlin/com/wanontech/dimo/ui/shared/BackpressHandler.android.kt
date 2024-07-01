package com.wanontech.dimo.ui.shared

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun BackpressHandler(onBack: () -> Unit) {
  BackHandler(onBack = onBack)
}
