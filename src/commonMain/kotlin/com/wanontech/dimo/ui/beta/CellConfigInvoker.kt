import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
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
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.Bandwidth
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.ServingCellCfgInfo
import com.wanontech.dimo.module.beta.lmt.MessageGetArfcn
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnCfg
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_band
import com.wanontech.dimo.resources.label_bandwidth
import com.wanontech.dimo.resources.label_earfcn
import com.wanontech.dimo.resources.label_plmn
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.FormDialog
import compose.icons.TablerIcons
import compose.icons.tablericons.Adjustments
import org.jetbrains.compose.resources.stringResource

@Composable
fun CellConfigInvoker(
  module: Module.ModuleBeta,
  enqueue: (MessageBeta) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }

  IconButton({
    enqueue(MessageGetArfcn())
    showDialog.targetState = true
  }) {
    Icon(
      imageVector = TablerIcons.Adjustments,
      "cell",
      modifier = Modifier.size(24.dp),
      tint = if (module.active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
    )
  }

  var current by remember(module.cellCfg) { mutableStateOf(module.cellCfg ?: ServingCellCfgInfo()) }

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_config),
      initial = current,
      action = {
        enqueue(
          MessageSysArfcnCfg(
            ServingCellCfgInfo().copy(
              ulEarfcn = current.ulEarfcn,
              dlEarfcn = current.dlEarfcn,
              band = current.band,
              bandwidth = current.bandwidth,
              plmn = current.plmn,
            ),
          ),
        )
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) {
      // band
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_band),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        BandSelect(current.band) { current = current.copy(band = it) }
      }

      // earfcn
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_earfcn),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
          value = current.dlEarfcn.toString(),
          onValueChange = {
            if (it.isNotBlank()) {
              current =
                current.copy(
                  dlEarfcn = it.toInt(),
                  ulEarfcn = if (DuplexMode.FDD == module.sysMode.mode) it.toInt() + 18_000 else 255,
                )
            }
          },
          modifier = Modifier.weight(1.0f),
          placeholder = {},
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        if (DuplexMode.FDD == module.sysMode.mode) {
          OutlinedTextField(
            value = current.ulEarfcn.toString(),
            onValueChange = {},
            modifier = Modifier.weight(1.0f).padding(horizontal = 4.dp),
            placeholder = {},
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
          )
        }
      }

      // bandwidth
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_bandwidth),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        BandwidthSelect(current.bandwidth) {
          current = current.copy(bandwidth = it)
        }
      }

      // plmn
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_plmn),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
          value = current.plmn,
          onValueChange = {
            current = current.copy(plmn = it)
          },
          modifier = Modifier.weight(1.0f),
          placeholder = {},
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandwidthSelect(
  selected: Bandwidth,
  onSelect: (Bandwidth) -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      OutlinedTextField(
        modifier = Modifier.menuAnchor(),
        readOnly = true,
        value = selected.note,
        onValueChange = {},
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = MaterialTheme.shapes.extraSmall,
      )
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        Bandwidth.entries.forEach {
          DropdownMenuItem(
            text = { Text(it.note) },
            onClick = {
              expanded = false
              onSelect(it)
            },
            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandSelect(
  selected: Band,
  onSelect: (Band) -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      OutlinedTextField(
        modifier = Modifier.menuAnchor(),
        readOnly = true,
        value = selected.note,
        onValueChange = {},
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = MaterialTheme.shapes.extraSmall,
      )
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        Band.entries.forEach {
          DropdownMenuItem(
            text = { Text(it.note) },
            onClick = {
              expanded = false
              onSelect(it)
            },
            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
          )
        }
      }
    }
  }
}
