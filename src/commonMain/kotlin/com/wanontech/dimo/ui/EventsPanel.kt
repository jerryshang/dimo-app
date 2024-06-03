package com.wanontech.dimo.ui

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.helper.fmt
import com.wanontech.helper.log
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun EventsPanel(
  events: List<Event>,
  modifier: Modifier = Modifier,
) {
  log("EventsPanel.recomposition", "events: $events")
  val listState = rememberLazyListState()
  LaunchedEffect(events) {
    if (events.isNotEmpty()) {
      listState.animateScrollToItem(events.size - 1)
    }
  }
  LazyColumn(
    modifier = modifier,
    state = listState,
    verticalArrangement = Arrangement.Center,
  ) {
    items(events) { event ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        val targetColor =
          when (event.type) {
            Event.Type.Success -> MaterialTheme.colorScheme.tertiary
            Event.Type.Info -> MaterialTheme.colorScheme.onPrimary
            Event.Type.Warning -> MaterialTheme.colorScheme.errorContainer
            Event.Type.Failed -> MaterialTheme.colorScheme.error
          }
        val textColor = remember { Animatable(Color.Transparent) }

        LaunchedEffect(Unit) {
          val blinkDuration = 200
          if (event.type != Event.Type.Info) {
            repeat(3) {
              textColor.animateTo(
                targetColor,
                animationSpec = tween(blinkDuration),
              )
              textColor.animateTo(
                Color.Transparent,
                animationSpec = tween(blinkDuration),
              )
            }
          }
          textColor.animateTo(
            targetColor,
            animationSpec = tween(durationMillis = blinkDuration),
          )
        }

        Text(
          text = event.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.fmt(),
          color = textColor.value,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.SansSerif,
        )
        Spacer(Modifier.requiredWidth(4.dp))
        Text(
          text = event.message,
          color = textColor.value,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.SansSerif,
        )
      }
    }
  }
}

@Composable
fun Event.Type.color() =
  when (this) {
    Event.Type.Success -> MaterialTheme.colorScheme.tertiary
    Event.Type.Info -> MaterialTheme.colorScheme.onPrimary
    Event.Type.Warning -> MaterialTheme.colorScheme.onErrorContainer
    Event.Type.Failed -> MaterialTheme.colorScheme.onError
  }
