package com.wanontech.dimo.ui.events

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wanontech.dimo.LocalEvents
import com.wanontech.dimo.LocalEventsHolder
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.aria_history
import com.wanontech.dimo.resources.title_events
import com.wanontech.helper.fmt
import compose.icons.TablerIcons
import compose.icons.tablericons.Trash
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@Composable
fun EventsPane(modifier: Modifier = Modifier) {
  val events = LocalEvents.current
  val eventsHolder = LocalEventsHolder.current

  var isAutoScrolling by remember { mutableStateOf(true) }
  val listState = rememberLazyListState()

  LaunchedEffect(events, isAutoScrolling) {
    if (isAutoScrolling && events.isNotEmpty()) {
      listState.animateScrollToItem(events.size - 1)
    }
  }

  Column(verticalArrangement = Arrangement.Top, modifier = modifier.padding(4.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(bottom = 4.dp),
    ) {
      Text(
        text = stringResource(Res.string.title_events),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.weight(1.0f))
      CopyInvoker(events = events)
      Icon(
        imageVector = TablerIcons.Trash,
        contentDescription = stringResource(Res.string.aria_history),
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(24.dp).clickable { eventsHolder.reset() }.padding(2.dp),
      )
    }

    LazyColumn(
      state = listState,
      verticalArrangement = Arrangement.Center,
      modifier =
        Modifier
          .pointerInput(Unit) {
            detectTapGestures(
              onDoubleTap = {
                isAutoScrolling = !isAutoScrolling
              },
            )
          },
    ) {
      items(events) { event ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
        ) {
          val targetColor = event.type.color()
          Text(
            text =
              event.t
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .time
                .fmt(),
            color = targetColor,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Start,
            lineHeight = 12.sp,
            letterSpacing = 0.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.requiredWidth(84.dp),
          )
          Spacer(Modifier.requiredWidth(4.dp))
          Text(
            text = event.message,
            color = targetColor,
            style = MaterialTheme.typography.labelSmall,
            lineHeight = 12.sp,
            fontFamily = FontFamily.SansSerif,
          )
        }
      }
    }
  }
}
