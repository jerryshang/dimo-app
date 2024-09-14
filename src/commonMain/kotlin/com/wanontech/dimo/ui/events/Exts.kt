package com.wanontech.dimo.ui.events

import androidx.compose.runtime.Composable
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors

@Composable
fun Event.Type.color() =
  when (this) {
    Event.Type.Success -> Colors.Neutral.elementActive
    Event.Type.Info -> Colors.Neutral.elementEmphasized
    Event.Type.Warning -> Colors.Neutral.warning
    Event.Type.Failed -> Colors.Neutral.error
  }
