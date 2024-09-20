package com.wanontech.dimo.ui.beta

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.home.widget.icon
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.Bolt
import compose.icons.tablericons.BoltOff

@Composable
fun BoardBeta(
  board: Board.BoardBeta,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current

  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    Crossfade(targetState = board.rfStatus == RfStatus.On) { state ->
      if (!state) {
        Icon(
          modifier = Modifier.size(Sizes.icon),
          imageVector = TablerIcons.BoltOff,
          contentDescription = null,
          tint = Colors.Dark.disabled,
        )
      } else {
        Icon(
          modifier = Modifier.size(Sizes.icon),
          imageVector = TablerIcons.Bolt,
          contentDescription = null,
          tint = Colors.Dark.active,
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = Sizes.blockPadding),
    ) {
      DuplexModeDialog(board = board)
      if (board.arfcnState.band.isActive()) {
        Column(
          modifier =
            Modifier
              .requiredWidth(48.dp)
              .padding(horizontal = Sizes.colGutter),
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "${board.arfcnState.band}",
            color = if (board.active) Colors.Dark.active else Colors.Dark.disabled,
            style = MaterialTheme.typography.labelSmall,
          )
          Text(
            text = "${board.arfcnState.current}",
            color = if (board.active) Colors.Dark.active else Colors.Dark.disabled,
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }
    }

    Icon(
      modifier = Modifier.size(Sizes.icon),
      imageVector = board.syncMode.icon(),
      contentDescription = null,
      tint = if (board.active) Colors.Dark.active else Colors.Dark.disabled,
    )

    // engineering
    if (prefs.engineering.engineeringEnabled && board.active) {
      DebugMenu(board = board)
    }
  }
}
