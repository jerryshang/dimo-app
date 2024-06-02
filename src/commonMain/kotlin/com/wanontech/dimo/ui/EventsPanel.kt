package com.wanontech.dimo.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.helper.fmt
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun EventsPanel(
  events: List<Event>,
  modifier: Modifier = Modifier,
) {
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
        Text(
          text = event.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.fmt(),
          color = MaterialTheme.colorScheme.onPrimary,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.SansSerif,
        )
        Spacer(Modifier.requiredWidth(4.dp))
        Text(
          text = event.message,
          color = MaterialTheme.colorScheme.onPrimary,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.SansSerif,
        )
      }
    }
  }
}
