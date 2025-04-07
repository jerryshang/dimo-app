package com.wanontech.dimo.ui.gamma

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalPrefs
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
fun BoardGamma(
  board: BoardGamma,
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

  Spacer(Modifier.size(Spacing.spacing04))

  if (board.active) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(Spacing.spacing04),
      verticalAlignment = Alignment.CenterVertically,
      modifier = modifier,
    ) {
      board.cellStates.forEach { cellState ->
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
          modifier = Modifier,
        ) {
          Text(
            text = cellState.idx.toString(),
            style = Typography.headingCompact02,
          )
          Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.width(48.dp),
          ) {
            Text(
              text = stringResource(cellState.gnbState.stringRes()),
              style = Typography.label01,
              color = MehTheme.colors.textPrimary,
            )
            Spacer(Modifier.size(Spacing.spacing03))
            Text(
              text = stringResource(cellState.airSyncState.stringRes()),
              style = Typography.label01,
              color = MehTheme.colors.textPrimary,
            )
          }
        }
      }
    }
  } else {
    Text(
      text = "gamma standby",
      style = Typography.label02,
      color = MehTheme.colors.textDisabled,
    )
  }
}
