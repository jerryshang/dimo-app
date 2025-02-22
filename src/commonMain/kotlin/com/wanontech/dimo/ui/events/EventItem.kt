package com.wanontech.dimo.ui.events

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.helper.ts
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography

@Composable
fun EventItem(
  event: Event,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.requiredWidth(100.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      Text(
        text = event.t.ts,
        style = Typography.bodyCompact01,
        color = event.level.color,
      )
    }

    Box(modifier = Modifier.size(Spacing.spacing02.dp))

    Text(
      text = event.message,
      style = Typography.bodyCompact01,
      color = event.level.color,
    )

    Box(modifier = Modifier.weight(1.0f))

    if (event.occurs > 1) {
      Badge(containerColor = event.level.color) {
        Text(text = event.occurs.toString())
      }
    }
  }
}

val Event.Level.color
  get() =
    when (this) {
      Event.Level.Debug -> Colors.textSecondary
      Event.Level.Info -> Colors.textPrimary
      Event.Level.Warning -> Colors.supportWarning
      Event.Level.Error -> Colors.supportError
    }
