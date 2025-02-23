package com.wanontech.dimo.ui.home.tab

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.merged
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_event_copied
import com.wanontech.dimo.ui.LocalEvents
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.events.EventItem
import dev.tireless.meh.AutoScrollList
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsTab(
  autoScroll: Boolean = true,
  updateAutoScroll: (Boolean) -> Unit = {},
) {
  val events =
    LocalEvents.current
      .filter { it.mode != Event.Mode.Transient }
      .merged
//      .sortedByDescending { it.id.toHexString() }
  val eventsHolder = LocalEventsHolder.current
  val clipboardManager = LocalClipboardManager.current

  AutoScrollList(
    items = events,
    itemContent = { item, onItemClick ->
      EventItem(
        event = item,
        modifier =
          Modifier
            .fillMaxWidth()
//            .heightIn(min = ControlSize.XSmall.dp)
            .combinedClickable(
              onLongClick = {
                clipboardManager.setText(
                  annotatedString =
                    buildAnnotatedString {
                      append(text = item.message)
                    },
                )
                eventsHolder.notify(message = Res.string.prompt_event_copied)
              },
            ) { onItemClick() },
      )
    },
    modifier = Modifier.padding(horizontal = Spacing.spacing04.dp),
    autoScroll = autoScroll,
    updateAutoScroll = updateAutoScroll,
  )

  LazyColumn(
    modifier =
      LocalBorder.current then
        Modifier
          .fillMaxWidth()
          .padding(horizontal = Spacing.spacing04.dp),
  ) {
    items(events) { event ->
      EventItem(
        event = event,
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = ControlSize.XSmall.dp)
            .combinedClickable(
              onLongClick = {
                clipboardManager.setText(
                  annotatedString =
                    buildAnnotatedString {
                      append(text = event.message)
                    },
                )
                eventsHolder.notify(message = Res.string.prompt_event_copied)
              },
            ) {},
      )
    }
  }
}
