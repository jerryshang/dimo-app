package com.wanontech.dimo.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.cd_arfcn_band_dropdown_collapsed
import com.wanontech.dimo.resources.cd_arfcn_band_dropdown_expanded
import com.wanontech.dimo.ui.components.ComboInput
import com.wanontech.dimo.ui.components.SlimTextField
import compose.icons.TablerIcons
import compose.icons.tablericons.Trash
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ArfcnInput(
  arfcn: Arfcn,
  updateArfcn: (Arfcn) -> Unit = {},
  bands: List<Band> = listOf(),
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  var bandExpanded by remember { mutableStateOf(false) }
  val bandContentDescription =
    if (bandExpanded) {
      stringResource(Res.string.cd_arfcn_band_dropdown_expanded)
    } else {
      stringResource(Res.string.cd_arfcn_band_dropdown_collapsed)
    }
  Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    // band
    ExposedDropdownMenuBox(
      expanded = bandExpanded,
      onExpandedChange = { bandExpanded = !bandExpanded },
      modifier = Modifier.semantics { contentDescription = bandContentDescription },
    ) {
      SlimTextField(
        modifier =
          Modifier
            .menuAnchor(MenuAnchorType.PrimaryEditable, true)
            .width(80.dp),
        readOnly = true,
        value = if (arfcn.band == Band.Unspecified || arfcn.band == Band.Unknown) "" else arfcn.band.note,
        onValueChange = {
        },
        enabled = enabled,
      )
      ExposedDropdownMenu(
        expanded = bandExpanded,
        onDismissRequest = { bandExpanded = false },
      ) {
        bands.forEach { option ->
          DropdownMenuItem(
            text = {
              Text(text = if (option == Band.Unspecified || option == Band.Unknown) "" else option.note)
            },
            onClick = {
              bandExpanded = false
              updateArfcn(arfcn.copy(band = option, dl = option.defaultArfcn))
            },
            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
          )
        }
      }
    }

    // dl arfcn
    ComboInput(
      value = arfcn.dl?.toString() ?: "",
      onValueChange = {
        updateArfcn(arfcn.copy(dl = it.toIntOrNull()))
      },
      options =
        arfcn.band.commonDownlinkEarfcns
          .toList()
          .map { it.toString() },
      modifier =
        Modifier
          .requiredWidth(100.dp)
          .onFocusChanged {
            if (!it.isFocused) {
              updateArfcn(arfcn.copy(dl = arfcn.dl ?: 0))
            }
          },
      enabled = enabled,
    )

    SlimTextField(
      readOnly = true,
      value = arfcn.ul?.toString() ?: "",
      onValueChange = {},
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      modifier = Modifier.requiredWidth(100.dp),
      enabled = enabled,
    )

    if (arfcn.gpsOffset != null) {
      SlimTextField(
        value = arfcn.gpsOffset.toString(),
        onValueChange = {
          if (it.isNotBlank()) {
            updateArfcn(arfcn.copy(gpsOffset = it.toInt()))
          }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.requiredWidth(100.dp),
        enabled = enabled,
      )
    }

    Icon(
      imageVector = TablerIcons.Trash,
      "reset",
      modifier =
        Modifier.size(24.dp).clickable {
          if (enabled) {
            updateArfcn(Arfcn.Unspecified)
          }
        },
    )
  }
}
