package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFactoryConfig
import com.wanontech.dimo.module.alpha.ap.MessageRecvRebootEnb
import compose.icons.TablerIcons
import compose.icons.tablericons.CircleHalf
import compose.icons.tablericons.CircleX
import kotlinx.coroutines.flow.StateFlow

@Composable
fun BottomBar(
  moduleStream: StateFlow<Module>,
  einStream: StateFlow<String>,
  eventsStream: StateFlow<List<Event>>,
  toggleModal: (ModalState) -> Unit,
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
      modifier = Modifier.weight(0.2f),
    )

    EventsPanel(events, modifier = Modifier.weight(0.6f).padding(4.dp))

    IconButton({
      enqueue(MessageAlpha(RecvPktType.RecvFactoryConfig, MessageRecvFactoryConfig()))
    }, modifier = Modifier) {
      Icon(
        imageVector = TablerIcons.CircleX,
        "reset to factory",
        modifier = Modifier.size(24.dp),
      )
    }
    IconButton({
      enqueue(MessageAlpha(RecvPktType.RecvRebootEnb, MessageRecvRebootEnb()))
    }, modifier = Modifier) {
      Icon(
        imageVector = TablerIcons.CircleHalf,
        "settings",
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
