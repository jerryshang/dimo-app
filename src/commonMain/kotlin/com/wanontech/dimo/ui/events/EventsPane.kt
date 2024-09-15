package com.wanontech.dimo.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.aria_history
import com.wanontech.dimo.resources.title_events
import com.wanontech.dimo.ui.EventsLayoutMode
import com.wanontech.dimo.ui.LocalEvents
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings
import compose.icons.TablerIcons
import compose.icons.tablericons.Minus
import compose.icons.tablericons.Trash
import org.jetbrains.compose.resources.stringResource

@Composable
fun EventsPane(modifier: Modifier = Modifier) {
  val updateLayout = LocalUpdateUiState.current
  val events = LocalEvents.current
  val eventsHolder = LocalEventsHolder.current

  var isAutoScrolling by remember { mutableStateOf(true) }
  val listState = rememberLazyListState()

  LaunchedEffect(events, isAutoScrolling) {
    if (isAutoScrolling && events.isNotEmpty()) {
      listState.animateScrollToItem(events.size - 1)
    }
  }

  Column(
    verticalArrangement = Arrangement.Top,
    modifier =
      modifier
        .background(Colors.widget, RoundedCornerShape(Sizes.cornerRadius))
        .padding(Spacings.spacing04),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(bottom = Sizes.rowGutter),
    ) {
      Text(
        text = stringResource(Res.string.title_events),
        style = MaterialTheme.typography.titleMedium,
        color = Colors.Neutral.elementActive,
      )
      Spacer(Modifier.weight(1.0f))
      CopyInvoker(events = events)
      Icon(
        imageVector = TablerIcons.Trash,
        contentDescription = stringResource(Res.string.aria_history),
        tint = Colors.Neutral.elementActive,
        modifier = Modifier.size(24.dp).clickable { eventsHolder.reset() }.padding(2.dp),
      )
      Icon(
        imageVector = TablerIcons.Minus,
        contentDescription = stringResource(Res.string.aria_history),
        tint = Colors.Neutral.elementActive,
        modifier =
          Modifier
            .size(24.dp)
            .clickable { updateLayout(EventsLayoutMode.Fixed) }
            .padding(2.dp),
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
      items(events, { event -> event.id.toString() }) {
        EventItem(it, modifier = Modifier.fillMaxWidth())
      }
    }
  }
}
