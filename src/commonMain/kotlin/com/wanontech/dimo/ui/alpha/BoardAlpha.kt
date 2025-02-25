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
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.SyncSource
import com.wanontech.dimo.module.alpha.GpsSyncState
import com.wanontech.dimo.module.alpha.temperatureThreshold
import com.wanontech.dimo.module.syncSource
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.board.iconName
import com.wanontech.dimo.ui.prefs.string
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import kotlinx.datetime.Clock
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun BoardAlpha(
  board: Board.BoardAlpha,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current

  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    Crossfade(targetState = board.rfStatus == RfStatus.On) { state ->
      if (state) {
        SvgIcon(
          name = "flash",
          size = IconSize.Small,
          tint = if (board.active) MehTheme.colors.supportSuccess else MehTheme.colors.iconDisabled,
        )
      } else {
        SvgIcon(
          name = "flash--off",
          size = IconSize.Small,
          tint = if (board.active) MehTheme.colors.iconSecondary else MehTheme.colors.iconDisabled,
        )
      }
    }
    Spacer(Modifier.size(Spacing.spacing02.dp))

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
          Spacer(Modifier.size(Spacing.spacing01.dp))
          Column(
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = "${board.arfcnState.band}",
              style = Typography.label01,
              color = if (board.active) MehTheme.colors.textPrimary else MehTheme.colors.textDisabled,
            )
            Spacer(Modifier.size(Spacing.spacing02.dp))
            Text(
              text = "${board.arfcnState.current}",
              style = Typography.label01,
              color = if (board.active) MehTheme.colors.textPrimary else MehTheme.colors.textDisabled,
            )
          }
        }
      }
    }

    Spacer(Modifier.size(Spacing.spacing02.dp))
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
              .offset(x = Spacing.spacing02.dp, y = -Spacing.spacing02.dp),
        )
      }
    }

    Spacer(Modifier.size(Spacing.spacing02.dp))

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

    Spacer(Modifier.size(Spacing.spacing02.dp))
    // engineering
    if (prefs.engineering.engineeringEnabled) {
      DebugMessagesMenu(board = board)
    }
  }
}
