package com.wanontech.dimo.ui.gamma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.ExtraServiceState
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.domain.BoardGamma.BoardTelemetry.Companion.thresholdTemperature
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
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun BoardGamma(
  board: BoardGamma,
  extraStateStream: MutableStateFlow<ExtraServiceState> = koinInject(named("extraStateStream")),
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val extraState by extraStateStream.collectAsState()

  Row(
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxSize(),
  ) {
    if (board.active) {
      if (prefs.engineering.engineeringEnabled) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.width(80.dp),
        ) {
          SvgIcon(
            name = "flash",
            tint = MehTheme.colors.iconPrimary,
            size = IconSize.Medium,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = board.telemetry.voltage.fmtVoltage(),
              style = Typography.label01,
            )
          }
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(80.dp),
      ) {
        SvgIcon(
          name = "temperature",
          tint =
            if (board.telemetry.temperature > thresholdTemperature ||
              board.telemetry.temperatureChip > thresholdTemperature ||
              board.telemetry.temperatureRf > thresholdTemperature
            ) {
              MehTheme.colors.supportError
            } else {
              MehTheme.colors.iconPrimary
            },
          size = IconSize.Medium,
        )
        Column {
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = "B",
              style = Typography.label01,
              color = if (board.telemetry.temperature > thresholdTemperature) MehTheme.colors.supportError else MehTheme.colors.textPrimary,
            )
            Text(
              text = board.telemetry.temperature.fmtTemperature(),
              style = Typography.label01,
              color = if (board.telemetry.temperature > thresholdTemperature) MehTheme.colors.supportError else MehTheme.colors.textPrimary,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = "C",
              style = Typography.label01,
              color =
                if (board.telemetry.temperatureChip >
                  thresholdTemperature
                ) {
                  MehTheme.colors.supportError
                } else {
                  MehTheme.colors.textPrimary
                },
            )
            Text(
              text = board.telemetry.temperatureChip.fmtTemperature(),
              style = Typography.label01,
              color =
                if (board.telemetry.temperatureChip >
                  thresholdTemperature
                ) {
                  MehTheme.colors.supportError
                } else {
                  MehTheme.colors.textPrimary
                },
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02)) {
            Text(
              text = "R",
              style = Typography.label01,
              color =
                if (board.telemetry.temperatureRf >
                  thresholdTemperature
                ) {
                  MehTheme.colors.supportError
                } else {
                  MehTheme.colors.textPrimary
                },
            )
            Text(
              text = board.telemetry.temperatureRf.fmtTemperature(),
              style = Typography.label01,
              color =
                if (board.telemetry.temperatureRf >
                  thresholdTemperature
                ) {
                  MehTheme.colors.supportError
                } else {
                  MehTheme.colors.textPrimary
                },
            )
          }
        }
      }

      Spacer(Modifier.size(Spacing.spacing04))
    }

    if (board.active) {
      listOf(board.cellStates.slice(0..1), board.cellStates.slice(2..3)).forEach { cellStates ->
        Column(
          modifier = Modifier,
        ) {
          cellStates.forEach { cellState ->
            val color =
              if (cellState.lastMatched > Clock.System.now() - 1.seconds) {
                MehTheme.colors.supportAccent
              } else {
                Color.Unspecified
              }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02),
              modifier = Modifier.width(140.dp).background(color = color, shape = RectangleShape),
            ) {
              SvgIcon(
                name = "number--${cellState.idx + 1}",
                tint = MehTheme.colors.iconPrimary,
                size = IconSize.Expressive,
              )
              Text(
                text = stringResource(cellState.gnbState.stringRes()),
                style = MehTheme.typography.label01,
                color = MehTheme.colors.textPrimary,
              )
              Text(
                text = Band.byArfcnDl(cellState.arfcn).note,
                style = MehTheme.typography.label01,
                color = MehTheme.colors.textPrimary,
              )
              Text(
                text = cellState.arfcn.label(),
                style = MehTheme.typography.label01,
                color = MehTheme.colors.textPrimary,
              )
            }
          }
        }
      }
    } else {
      Text(
        text = "Gamma Standby",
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
}

fun Int.label() = if (this <= 0) " " else this.toString()

fun Int.fmtVoltage() = if (this == Int.MIN_VALUE) "--" else String.format("%.2fV", this / 1000.0f)

fun Int.fmtTemperature() = if (this == Int.MIN_VALUE) "--" else String.format("%.0f℃", this / 1000.0f)
