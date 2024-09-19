package com.wanontech.dimo.ui.alpha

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.beta.icon
import com.wanontech.dimo.ui.prefs.string
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.Bolt
import compose.icons.tablericons.BoltOff
import compose.icons.tablericons.QuestionMark
import org.jetbrains.compose.resources.stringResource

@Composable
fun BoardAlpha(
  board: Board.BoardAlpha,
  enqueueRaw: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val enqueue = LocalEnqueue.current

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
          tint = Colors.Dark.idle,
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
      Text(
        text = stringResource(board.type.string()),
        color = if (board.active) Colors.Dark.emphasized else Colors.Dark.disabled,
        style = Types.hud,
        fontFamily = FontFamily.SansSerif,
      )
      if (board.arfcnState.band != Band.Unspecified && board.arfcnState.band != Band.Unknown) {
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
              color = if (board.active) Colors.Dark.active else Colors.Dark.idle,
              style = MaterialTheme.typography.labelSmall,
            )
            Text(
              text = "${board.arfcnState.current}",
              color = if (board.active) Colors.Dark.active else Colors.Dark.idle,
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }
    }

    Icon(
      modifier = Modifier.size(Sizes.icon),
      imageVector = board.workMode?.syncMode?.icon() ?: TablerIcons.QuestionMark,
      contentDescription = null,
      tint = if (board.active) Colors.Dark.active else Colors.Dark.idle,
    )

    // engineering
    if (prefs.engineering.engineeringEnabled) {
      DebugMessagesMenu(
        board = board,
        enqueue = enqueue,
        enqueueRaw = enqueueRaw,
      )
    }
  }
}
