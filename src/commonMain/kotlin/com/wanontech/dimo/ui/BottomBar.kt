package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import kotlinx.coroutines.flow.StateFlow

@Composable
fun BottomBar(
  moduleStream: StateFlow<Module>,
  einStream: StateFlow<Ein>,
  eventsStream: StateFlow<List<Event>>,
  updateEin: (String) -> Unit,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val module by moduleStream.collectAsState()
  val ein by einStream.collectAsState()
  val events by eventsStream.collectAsState()

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.SpaceAround,
    verticalAlignment = Alignment.Bottom,
  ) {
    FunctionModePanel(
      module = module,
      ein = ein,
      updateEin = updateEin,
      enqueue = enqueue,
      modifier = Modifier.weight(0.4f),
    )

    EventsPanel(events, modifier = Modifier.weight(0.6f).padding(4.dp))

//    AlphaMessages(enqueue)
  }
}
