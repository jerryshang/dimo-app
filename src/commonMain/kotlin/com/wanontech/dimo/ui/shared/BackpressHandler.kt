package com.wanontech.dimo.ui.shared

import androidx.compose.runtime.Composable

@Composable
expect fun BackpressHandler(onBack: () -> Unit = {})
