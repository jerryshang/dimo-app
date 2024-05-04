package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.ALPHA_BANDS
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.module.alpha.ChinaOperator
import compose.icons.TablerIcons
import compose.icons.tablericons.Refresh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandConfigInput(
  cfg: BandConfig,
  updateBandCfg: (BandConfig) -> Unit,
  operator: ChinaOperator,
  modifier: Modifier = Modifier,
  main: Boolean = false,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    Text(
      text = if (main) "Band" else "",
      modifier = Modifier.requiredWidth(120.dp),
      style = MaterialTheme.typography.titleMedium,
    )

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      OutlinedTextField(
        modifier = Modifier.menuAnchor().width(120.dp),
        readOnly = true,
        value = if (cfg.band == Band.Unspecified || cfg.band == Band.Unknown) "" else cfg.band.note,
        onValueChange = { },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = MaterialTheme.shapes.extraSmall,
//        supportingText = { Text(text = "") },
      )
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        ALPHA_BANDS.forEach { option ->
          DropdownMenuItem(
            text = {
              Text(text = if (option == Band.Unspecified || option == Band.Unknown) "" else option.note)
            },
            onClick = {
              expanded = false
              updateBandCfg(cfg.copy(band = option))
            },
            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
          )
        }
      }
    }

    Text(
      text = "Earfcn",
      modifier = Modifier.padding(horizontal = 4.dp),
      style = MaterialTheme.typography.titleSmall,
    )

    OutlinedTextField(
      value = cfg.earfcn.toString(),
      onValueChange = {
        updateBandCfg(cfg.copy(earfcn = if (it.isNotBlank()) it.toInt() else 0))
      },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
//      supportingText = {
//        Text(
//          text =
//            (DOWNLINK_EARFCN[cfg.band]?.let { "${it.first}~${it.last}" } ?: "") +
//              ": " +
//              (DOWNLINK_EARFCN_COMMON[cfg.band]?.joinToString() ?: ""),
//        )
//      },
      modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
    )

    OutlinedTextField(
      readOnly = true,
      value = cfg.ulEarfcn.toString(),
      onValueChange = {},
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
//      supportingText = { Text(text = "") },
      modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
    )

    IconButton({
      updateBandCfg(BandConfig(if (main) operator.band else Band.Unspecified, 0, null))
    }, modifier = Modifier) {
      Icon(
        imageVector = TablerIcons.Refresh,
        "reset",
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
