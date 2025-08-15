package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.SyncSource
import com.wanontech.dimo.board.alpha.GpsSyncState
import com.wanontech.dimo.board.alpha.temperatureThreshold
import com.wanontech.dimo.board.syncSource
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.board.iconName
import com.wanontech.dimo.ui.prefs.string
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun BoardAlpha(
  board: Board.BoardAlpha,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current

  Crossfade(targetState = board.rfStatus == RfStatus.On) { state ->
    if (state) {
      SvgIcon(
        name = "flash",
        size = IconSize.Expressive,
        tint = if (board.active) MehTheme.colors.supportSuccess else MehTheme.colors.iconDisabled,
      )
    } else {
      SvgIcon(
        name = "flash--off",
        size = IconSize.Expressive,
        tint = if (board.active) MehTheme.colors.iconSecondary else MehTheme.colors.iconDisabled,
      )
    }
  }

  Row(
    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02),
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier,
    ) {
      Text(
        text = stringResource(board.type.string()),
        style = Typography.heading03,
        color = if (board.active) MehTheme.colors.textPrimary else MehTheme.colors.textDisabled,
      )
      if (board.arfcnState.band != Band.Unspecified && board.arfcnState.band != Band.Unknown) {
        if (board.arfcnState.band.isActive()) {
          Spacer(Modifier.size(Spacing.spacing01))
          Column(
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = "${board.arfcnState.band}",
              style = Typography.label01,
              color = if (board.active) MehTheme.colors.textPrimary else MehTheme.colors.textDisabled,
            )
            Spacer(Modifier.size(Spacing.spacing02))
            Text(
              text = "${board.arfcnState.current}",
              style = Typography.label01,
              color = if (board.active) MehTheme.colors.textPrimary else MehTheme.colors.textDisabled,
            )
          }
        }
      }
    }

    Box {
      SvgIcon(
        name = board.syncSource.iconName,
        size = IconSize.Small,
        tint = if (board.active) MehTheme.colors.iconPrimary else MehTheme.colors.iconDisabled,
      )

      if (board.syncSource == SyncSource.Gps) {
        SvgIcon(
          name = board.gpsSyncState.iconName,
          size = IconSize.XSmall,
          tint =
            if (board.active) {
              when (board.gpsSyncState) {
                GpsSyncState.Success -> MehTheme.colors.supportSuccess
                GpsSyncState.Failed -> MehTheme.colors.supportError
                GpsSyncState.Unknown -> MehTheme.colors.supportWarning
              }
            } else {
              MehTheme.colors.iconDisabled
            },
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .offset(x = Spacing.spacing02, y = -Spacing.spacing02),
        )
      }
    }

    val temperatureWarning =
      (board.temperature ?: 0) > temperatureThreshold &&
        board.temperatureTime > Clock.System.now() - 5.seconds

    SvgIcon(
      name = "temperature",
      size = IconSize.Small,
      tint =
        if (board.active) {
          if (temperatureWarning) {
            MehTheme.colors.supportWarning
          } else {
            MehTheme.colors.iconPrimary
          }
        } else {
          MehTheme.colors.iconDisabled
        },
    )

    // engineering
    if (prefs.engineering.engineeringEnabled) {
      DebugMessagesMenu(board = board)
    }
  }
}
