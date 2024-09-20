package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.alpha.GpsSyncState
import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.module.alpha.temperatureThreshold
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.prefs.string
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.Bolt
import compose.icons.tablericons.BoltOff
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Temperature
import kotlinx.datetime.Clock
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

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
    val tint =
      if (!board.active) {
        Colors.Dark.disabled
      } else {
        if (board.rfStatus == RfStatus.On) {
          Colors.Dark.active
        } else {
          Colors.Dark.idle
        }
      }
    Crossfade(targetState = board.rfStatus == RfStatus.On) { state ->
      if (!state) {
        Icon(
          modifier = Modifier.padding(Sizes.iconPadding).size(Sizes.icon),
          imageVector = TablerIcons.BoltOff,
          contentDescription = null,
          tint = tint,
        )
      } else {
        Icon(
          modifier = Modifier.padding(Sizes.iconPadding).size(Sizes.icon),
          imageVector = TablerIcons.Bolt,
          contentDescription = null,
          tint = tint,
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
    }

    Box {
      Icon(
        modifier = Modifier.padding(Sizes.iconPadding).size(Sizes.icon),
        imageVector = board.workMode?.syncMode?.icon() ?: TablerIcons.QuestionMark,
        contentDescription = null,
        tint = if (board.active) Colors.Dark.active else Colors.Dark.disabled,
      )
      if (board.workMode?.syncMode == SyncMode.Gps) {
        Icon(
          imageVector = board.gpsSyncState.icon(),
          contentDescription = null,
          modifier =
            Modifier
              .requiredSize(Sizes.sub)
              .align(Alignment.TopEnd)
              .offset(x = Spacings.spacing02, y = -Spacings.spacing02),
          tint =
            if (board.active) {
              when (board.gpsSyncState) {
                GpsSyncState.Success -> Colors.success
                GpsSyncState.Failed -> Colors.warning
                GpsSyncState.Unknown -> Colors.idle
              }
            } else {
              Colors.Dark.disabled
            },
        )
      }
    }

    val temperatureWarning =
      (board.temperature ?: 0) > temperatureThreshold &&
        board.temperatureTime > Clock.System.now() - 5.seconds
    Icon(
      modifier = Modifier.padding(Sizes.iconPadding).size(Sizes.icon),
      imageVector = TablerIcons.Temperature,
      contentDescription = null,
      tint =
        if (board.active) {
          if (temperatureWarning) {
            Colors.error
          } else {
            Colors.Dark.active
          }
        } else {
          Colors.Dark.disabled
        },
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
