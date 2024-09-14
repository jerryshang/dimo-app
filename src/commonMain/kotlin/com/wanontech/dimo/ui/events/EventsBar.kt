package com.wanontech.dimo.ui.events

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.EventsLayoutMode
import com.wanontech.dimo.ui.LocalEvents
import com.wanontech.dimo.ui.LocalUpdateUiState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsBar(modifier: Modifier = Modifier) {
  val updateLayout = LocalUpdateUiState.current
  val events = LocalEvents.current
  LazyColumn(
    modifier =
      modifier
        .fillMaxSize()
        .combinedClickable(
          onLongClick = {
            updateLayout(EventsLayoutMode.Floating)
          },
          onDoubleClick = {
            updateLayout(EventsLayoutMode.Floating)
          },
        ) {},
  ) {
    items(events) { event ->
      EventItem(event = event)
    }
  }
}
