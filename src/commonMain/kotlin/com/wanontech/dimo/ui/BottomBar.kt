package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.WorkMode
import com.wanontech.dimo.ui.beta.WorkModePanel
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.SlidersH
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

@Composable
fun BottomBar(
  moduleStream: StateFlow<Module>,
  einStream: StateFlow<String>,
  eventsStream: StateFlow<List<Event>>,
  toggleModal: (ModalState) -> Unit,
  modifier: Modifier = Modifier,
  updateEin: (String) -> Unit,
  enqueue: (MessageBeta) -> Unit,
) {
  val workMode by moduleStream.map {
    if (it is Module.ModuleBeta) it.workMode else WorkMode.Unknown
  }.collectAsState(WorkMode.Unknown)
  val ein by einStream.collectAsState()
  val events by eventsStream.collectAsState()

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.SpaceAround,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    WorkModePanel(
      workMode = workMode,
      ein = ein,
      updateEin = updateEin,
      enqueue = enqueue,
      modifier = Modifier,
    )

    EventsPanel(events, modifier = Modifier.weight(1.0f))

    IconButton({ toggleModal(ModalState.Settings) }) {
      Icon(
        imageVector = FontAwesomeIcons.Solid.SlidersH,
        "settings",
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
