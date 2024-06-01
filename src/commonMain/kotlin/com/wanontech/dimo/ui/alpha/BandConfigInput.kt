package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_band
import com.wanontech.dimo.resources.label_earfcn
import com.wanontech.dimo.resources.text_earfcn
import com.wanontech.dimo.resources.text_offset
import compose.icons.TablerIcons
import compose.icons.tablericons.Trash
import org.jetbrains.compose.resources.stringResource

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
      text =
        if (main) {
          stringResource(Res.string.label_band)
        } else {
          ""
        },
      modifier = Modifier.requiredWidth(120.dp),
      style = MaterialTheme.typography.titleMedium,
    )

    Column(modifier = Modifier.fillMaxWidth()) {
      var expanded by remember { mutableStateOf(false) }

      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ExposedDropdownMenuBox(
          expanded = expanded,
          onExpandedChange = { expanded = !expanded },
        ) {
          OutlinedTextField(
            modifier = Modifier.menuAnchor().width(100.dp),
            readOnly = true,
            value = if (cfg.band == Band.Unspecified || cfg.band == Band.Unknown) "" else cfg.band.note,
            onValueChange = { },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.extraSmall,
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
          stringResource(Res.string.label_earfcn),
          modifier = Modifier.padding(horizontal = 8.dp),
          style = MaterialTheme.typography.bodyMedium,
        )

        OutlinedTextField(
          value = cfg.earfcn.toString(),
          onValueChange = {
            if (it.isNotBlank()) {
              updateBandCfg(cfg.copy(earfcn = it.toInt()))
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.requiredWidth(92.dp).padding(horizontal = 4.dp),
        )

        OutlinedTextField(
          readOnly = true,
          value = cfg.ulEarfcn.toString(),
          onValueChange = {},
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.requiredWidth(92.dp).padding(horizontal = 4.dp),
        )

        if (cfg.gpsOffset != null) {
          OutlinedTextField(
            value = cfg.gpsOffset.toString(),
            onValueChange = {
              if (it.isNotBlank()) {
                updateBandCfg(cfg.copy(gpsOffset = it.toInt()))
              }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.requiredWidth(92.dp).padding(horizontal = 4.dp),
          )
        } else {
          Spacer(modifier = Modifier.requiredWidth(100.dp))
        }

        IconButton({
          updateBandCfg(
            BandConfig(
              if (main) operator.band else Band.Unspecified,
              0,
              operator.gpsOffset,
            ),
          )
        }, modifier = Modifier) {
          Icon(
            imageVector = TablerIcons.Trash,
            "reset",
            modifier = Modifier.size(24.dp),
          )
        }
      }
      Text(
        text =
          if (cfg.band == Band.Unknown || cfg.band == Band.Unspecified) {
            ""
          } else {
            stringResource(
              Res.string.text_earfcn,
              cfg.band.dlEarfcn.let { "${it.first}~${it.last}" },
              cfg.band.commonDownlinkEarfcns.joinToString(),
            ) + (
              cfg.band.commonGpsOffsets?.let {
                " " +
                  stringResource(
                    Res.string.text_offset,
                    it.joinToString(),
                  )
              } ?: ""
            )
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
