package com.wanontech.dimo.ui.events

import androidx.compose.runtime.Composable
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors

@Composable
fun Event.Level.color() =
  when (this) {
    Event.Level.Success -> Colors.active
    Event.Level.Info -> Colors.emphasized
    Event.Level.Warning -> Colors.warning
    Event.Level.Failed -> Colors.error
  }
