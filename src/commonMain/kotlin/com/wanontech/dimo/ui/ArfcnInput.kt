package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_arfcn_dl
import com.wanontech.dimo.resources.label_arfcn_ul
import com.wanontech.dimo.resources.label_band
import com.wanontech.dimo.resources.label_gpsoffset
import dev.tireless.meh.ComboBox
import dev.tireless.meh.Dropdown
import dev.tireless.meh.GapSize
import dev.tireless.meh.Input
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

fun BandConfig.toArfcn(): Arfcn = Arfcn(this.band, this.earfcn, this.gpsOffset)

fun Arfcn.toBandConfig(): BandConfig = BandConfig(this.band, this.dl, this.gpsOffset)

data class Arfcn(
  val band: Band,
  val dl: Int?,
  val gpsOffset: Int?,
) {
  val ul: Int? =
    dl?.let { it + (if (DuplexMode.FDD == band.mode && 4 == band.generation) 18_000 else 0) }

  val valid: Boolean = dl != null && dl in band.dlEarfcn

  companion object {
    val Unspecified = Arfcn(Band.Unspecified, 0, 0)
  }
}

@Composable
fun ArfcnInput(
  arfcn: Arfcn,
  updateArfcn: (Arfcn) -> Unit = {},
  bands: List<Band> = listOf(),
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  showLabel: Boolean = true,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing05.dp),
  ) {
    // band
    Dropdown(
      options = bands.associateWith { if (it == Band.Unspecified || it == Band.Unknown) "" else it.note },
      onOptionSelected = { updateArfcn(arfcn.copy(band = it, dl = it.defaultArfcn)) },
      label = if (showLabel) stringResource(Res.string.label_band) else null,
      selectedOption = arfcn.band,
      enabled = enabled,
      modifier = Modifier.width(120.dp),
    )

    // dl arfcn
    ComboBox(
      value = arfcn.dl?.toString() ?: "",
      onValueChange = { updateArfcn(arfcn.copy(dl = it.toIntOrNull())) },
      options =
        arfcn.band.commonDownlinkEarfcns
          .toList()
          .associateWith { it.toString() },
      label = if (showLabel) stringResource(Res.string.label_arfcn_dl) else null,
      enabled = enabled,
      modifier = Modifier.weight(1.0f),
    )

    Input(
      readOnly = true,
      value = arfcn.ul?.toString() ?: "",
      onValueChange = {},
      modifier = Modifier.requiredWidth(80.dp),
      enabled = enabled,
      label = if (showLabel) stringResource(Res.string.label_arfcn_ul) else null,
    )

    if (arfcn.gpsOffset != null) {
      Input(
        value = arfcn.gpsOffset.toString(),
        onValueChange = {
          if (it.isNotBlank()) {
            updateArfcn(arfcn.copy(gpsOffset = it.toInt()))
          }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.requiredWidth(60.dp),
        enabled = enabled,
        label = if (showLabel) stringResource(Res.string.label_gpsoffset) else null,
      )
    }

    MonoIconButton(
      onClick = {
        if (enabled) {
          updateArfcn(Arfcn.Unspecified)
        }
      },
      icon = "trash-can",
      iconSize = IconSize.Small,
      size = ControlSize.Medium,
      gap = GapSize.Dense,
      color = Colors.iconPrimary,
      modifier = Modifier,
    )
  }
}
