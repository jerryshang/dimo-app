package com.wanontech.dimo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.dokar.sonner.Toaster
import com.dokar.sonner.listen
import com.dokar.sonner.rememberToasterState
import com.wanontech.dimo.Event
import com.wanontech.dimo.merged
import com.wanontech.dimo.ui.events.color
import com.wanontech.dimo.ui.events.toToast
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes

@Composable
fun EventsToaster(
  onRemoveMessage: (id: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val density = LocalDensity.current
  val toaster = rememberToasterState(onToastDismissed = { onRemoveMessage(it.id as String) })

  val events =
    LocalEvents.current
      .filter {
        it.mode != Event.Mode.Silent
      }.filter {
        prefs.engineering.engineeringEnabled ||
          it.level != Event.Level.Debug
      }.merged
  val currentEvents by rememberUpdatedState(events)

  LaunchedEffect(toaster) {
    toaster.listen {
      currentEvents
        .map(Event::toToast)
        .lastOrNull()
    }
  }

  Toaster(
    state = toaster,
    maxVisibleToasts = 1,
    contentColor = { toast -> toast.type.color() },
    background = { _ -> Brush.linearGradient(colors = listOf(Colors.widget, Colors.widget)) },
    border = { BorderStroke(0.dp, Colors.widget) },
    shape = { RectangleShape },
    alignment = Alignment.TopCenter,
    offset = IntOffset(0, with(density) { Sizes.topBarHeight.toPx() }.toInt()),
    modifier = modifier,
  )
}
