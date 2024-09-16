package com.wanontech.dimo.ui.events

import androidx.compose.runtime.Composable
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors

@Composable
fun Event.Type.color() =
  when (this) {
    Event.Type.Success -> Colors.active
    Event.Type.Info -> Colors.emphasized
    Event.Type.Warning -> Colors.warning
    Event.Type.Failed -> Colors.error
  }
