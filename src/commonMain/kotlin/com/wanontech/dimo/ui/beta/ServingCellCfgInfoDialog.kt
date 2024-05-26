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
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.ServingCellCfgInfo
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnCfg
import com.wanontech.dimo.ui.FormDialog
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower

@Composable
fun ServingCellCfgInfoDialog(
  module: Module.ModuleBeta,
  enqueue: (MessageBeta) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton({
    showDialog.targetState = true
  }) {
    Icon(
      imageVector = FontAwesomeIcons.Solid.BroadcastTower,
      "cell",
      modifier = Modifier.size(24.dp),
      tint = if (module.active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
    )
  }

  var current by remember(module) { mutableStateOf(module.cellCfg ?: ServingCellCfgInfo()) }

  AnimatedVisibility(showDialog) {
    FormDialog(
      "Work Config",
      current,
      action = {
        enqueue(MessageSysArfcnCfg(it))
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) {
      // ulearfcn
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
//              text = stringResource(R.string.label_records_criteria_imsi),
          text = "UlEarfcn",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          modifier = Modifier.weight(1.0f),
          placeholder = {},
          value = current.ulEarfcn.toString(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          onValueChange = {
            current = current.copy(ulEarfcn = it.toInt())
          },
          singleLine = true,
        )
      }

      // dlearfn
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
//              text = stringResource(R.string.label_records_criteria_imsi),
          text = "DlEarfcn",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          modifier = Modifier.weight(1.0f),
          placeholder = {},
          value = current.dlEarfcn.toString(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          onValueChange = {
            current = current.copy(dlEarfcn = it.toInt())
          },
          singleLine = true,
        )
      }

      // bandwidth
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
//              text = stringResource(R.string.label_records_criteria_imsi),
          text = "Bandwidth",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        BandwidthSelect(current.bandwidth) { current = current.copy(bandwidth = it) }
      }

      // band
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
//              text = stringResource(R.string.label_records_criteria_imsi),
          text = "Band",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        BandSelect(current.band) { current = current.copy(band = it) }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandwidthSelect(
  current: Bandwidth,
  onSelect: (Bandwidth) -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var expanded by remember { mutableStateOf(false) }
    val selectedOption by remember { mutableStateOf(current) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      TextField(
        modifier = Modifier.menuAnchor(),
        readOnly = true,
        value = selectedOption.note,
        onValueChange = {},
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = MaterialTheme.shapes.extraSmall,
      )
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        Band.entries.forEach { selectionOption ->
          DropdownMenuItem(
            text = {
              Text(
                selectionOption.note,
              )
            },
            onClick = {
              expanded = false
              onSelect(selectedOption)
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
  current: Band,
  onSelect: (Band) -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var expanded by remember { mutableStateOf(false) }
    val selectedOption by remember { mutableStateOf(current) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      TextField(
        modifier = Modifier.menuAnchor(),
        readOnly = true,
        value = selectedOption.note,
        onValueChange = {},
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = MaterialTheme.shapes.extraSmall,
      )
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        Band.entries.forEach { selectionOption ->
          DropdownMenuItem(
            text = {
              Text(
                selectionOption.note,
              )
            },
            onClick = {
              expanded = false
              onSelect(selectedOption)
            },
            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
          )
        }
      }
    }
  }
}
