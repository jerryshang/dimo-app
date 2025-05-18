package com.wanontech.dimo.ui.gamma

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.ExtraServiceState
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalPrefs
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.core.qualifier.named

@Composable
fun BoardGamma(
  board: BoardGamma,
  extraStateStream: MutableStateFlow<ExtraServiceState> = koinInject(named("extraStateStream")),
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val extraState by extraStateStream.collectAsState()
  println("relay: ${extraState.relay}")

  if (prefs.engineering.engineeringEnabled) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SvgIcon(
        name = "flash",
        tint = MehTheme.colors.iconPrimary,
        size = IconSize.Medium,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
//        Text(
//          text = "电压",
//          style = Typography.label01,
//        )
        Text(
          text = board.telemetry.voltage.fmtFloat(),
          style = Typography.label01,
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SvgIcon(
          name = "temperature",
          tint = MehTheme.colors.iconPrimary,
          size = IconSize.Medium,
        )
        Column {
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = "B",
              style = Typography.label01,
            )
            Text(
              text = board.telemetry.temperature.fmtFloat(),
              style = Typography.label01,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = "C",
              style = Typography.label01,
            )
            Text(
              text = board.telemetry.temperatureChip.fmtFloat(),
              style = Typography.label01,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = "R",
              style = Typography.label01,
            )
            Text(
              text = board.telemetry.temperatureRf.fmtFloat(),
              style = Typography.label01,
            )
          }
        }
      }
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
        Column(
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.width(60.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
            modifier = Modifier,
          ) {
            Text(
              text = (cellState.idx + 1).toString(),
              style = Typography.heading03,
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
            ) {
              Text(
                text = stringResource(cellState.gnbState.stringRes()),
                style = Typography.label02,
                color = MehTheme.colors.textPrimary,
              )
//              Text(
//                text = stringResource(cellState.airSyncState.stringRes()),
//                style = Typography.label01,
//                color = MehTheme.colors.textPrimary,
//              )
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
            modifier = Modifier.height(24.dp),
          ) {
            Text(
              text = Band.byArfcnDl(cellState.arfcn).note,
              style = Typography.label01,
              color = MehTheme.colors.textPrimary,
            )
            Text(
              text = cellState.arfcn.label(),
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
  if (prefs.gammaPrefs.relayEnabled) {
    Spacer(modifier = Modifier.width(Spacing.spacing03))
    SvgIcon(
      name = "switch-layer-2",
      tint = if (extraState.relay) MehTheme.colors.supportSuccess else MehTheme.colors.supportWarning,
      size = IconSize.Medium,
    )
  }
}

fun Int.label() = if (this <= 0) " " else this.toString()

fun Int.fmtFloat() = if (this == Int.MIN_VALUE) "--" else String.format("%.2f", this / 1000.0f)
