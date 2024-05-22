package com.wanontech.dimo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun AppTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = MaterialTheme.colorScheme.copy(),
    shapes = MaterialTheme.shapes.copy(),
    typography = MaterialTheme.typography.copy(),
    content = content,
  )
}
