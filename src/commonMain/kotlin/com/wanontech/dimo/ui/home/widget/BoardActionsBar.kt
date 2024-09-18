package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.ui.LocalBoardConfig
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalModule
import com.wanontech.dimo.ui.LocalUpdateBoardConfig
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.Adjustments
import compose.icons.tablericons.Bolt
import compose.icons.tablericons.BoltOff

@Composable
fun BoardActionsBar(modifier: Modifier = Modifier) {
  val eventsHolder = LocalEventsHolder.current
  val boardConfig = LocalBoardConfig.current
  val updateBoardConfig = LocalUpdateBoardConfig.current

  val module = LocalModule.current

  val updateUiState = LocalUpdateUiState.current

  Column(
    modifier =
      modifier
        .background(
          color = Colors.container,
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Colors.background,
          shape = MaterialTheme.shapes.extraSmall,
        ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    IconButton(
      onClick = {
        eventsHolder.notify(Event.Level.Warning, message = "Not implemented yet.")
      },
      modifier = Modifier.size(Sizes.buttonBigger),
    ) {
      Icon(
        imageVector = TablerIcons.Adjustments,
        contentDescription = null,
        tint = Colors.active,
        modifier = Modifier.size(Sizes.iconBigger),
      )
    }

    IconButton(
      onClick = {
        eventsHolder.notify(Event.Level.Warning, message = "Not implemented yet.")
      },
      modifier =
        Modifier
          .size(Sizes.buttonBigger)
          .background(
            color = if (module.rfStatus == RfStatus.Off) Color.Unspecified else Colors.background,
            shape = MaterialTheme.shapes.extraSmall,
          ),
    ) {
      Crossfade(targetState = module.rfStatus) { rf ->
        if (rf == RfStatus.Off) {
          Icon(
            imageVector = TablerIcons.BoltOff,
            contentDescription = null,
            tint = Colors.idle,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        } else {
          Icon(
            imageVector = TablerIcons.Bolt,
            contentDescription = null,
            tint = Colors.active,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        }
      }
    }
  }
}
