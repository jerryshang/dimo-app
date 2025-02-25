package com.wanontech.dimo.ui.beta

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.syncSource
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.board.iconName
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography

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
      DuplexModeInvoker(board = board)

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
          Spacer(Modifier.size(Spacing.spacing01.dp))
          Text(
            text = "${board.arfcnState.current}",
            style = Typography.label01,
            color = if (board.active) MehTheme.colors.textPrimary else MehTheme.colors.textDisabled,
          )
        }
      }
    }

    Spacer(Modifier.size(Spacing.spacing02.dp))
    SvgIcon(
      name = board.syncSource.iconName,
      size = IconSize.Small,
      tint = if (board.active) MehTheme.colors.iconPrimary else MehTheme.colors.iconDisabled,
    )

    Spacer(Modifier.size(Spacing.spacing02.dp))
    // engineering
    if (prefs.engineering.engineeringEnabled && board.active) {
      DebugMenu(board = board)
    }
  }
}
