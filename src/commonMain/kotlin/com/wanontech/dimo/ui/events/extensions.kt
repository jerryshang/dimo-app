@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.events

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.wanontech.dimo.Event

@Composable
fun Event.Type.color() =
  when (this) {
    Event.Type.Success -> MaterialTheme.colorScheme.primary
    Event.Type.Info -> MaterialTheme.colorScheme.onSurfaceVariant
    Event.Type.Warning -> MaterialTheme.colorScheme.error
    Event.Type.Failed -> MaterialTheme.colorScheme.error
  }
