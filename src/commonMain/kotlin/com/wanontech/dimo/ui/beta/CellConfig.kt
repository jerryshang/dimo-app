import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.Bandwidth
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.ServingCellCfgInfo
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnCfg
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Regular
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.regular.WindowClose
import compose.icons.fontawesomeicons.solid.BroadcastTower

@Composable
fun ServingCellCfgInfoButton(enqueue: (MessageBeta) -> Unit) {
  val showDialog = remember { MutableTransitionState(false) }
  AnimatedVisibility(showDialog) {
    ServingCellCfgInfoDialog(
      cfgInfo = ServingCellCfgInfo(),
      updateConfig = {
        enqueue(MessageSysArfcnCfg(it))
      },
      toggleDialog = {
        showDialog.targetState = false
      },
    )
  }

  IconButton({
    showDialog.targetState = true
  }) {
    Icon(
      imageVector = FontAwesomeIcons.Solid.BroadcastTower,
      "cell",
      modifier = Modifier.size(24.dp),
    )
  }
}

@Composable
fun ServingCellCfgInfoDialog(
  cfgInfo: ServingCellCfgInfo,
  updateConfig: (ServingCellCfgInfo) -> Unit,
  modifier: Modifier = Modifier,
  toggleDialog: (Boolean) -> Unit = {},
) {
//  val ctx = LocalContext.current

  var cfg by remember { mutableStateOf(cfgInfo) }

  LaunchedEffect(true) {
  }

  Dialog(
    properties =
      DialogProperties(
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = false,
      ),
    onDismissRequest = { toggleDialog(false) },
  ) {
//    val systemUiController: SystemUiController = rememberSystemUiController()
//    systemUiController.isSystemBarsVisible = false

    Surface(
      shape = MaterialTheme.shapes.small,
      modifier = modifier.width(640.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          // dialog title
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(bottom = 16.dp)
                .semantics {
//                  contentDescription = ctx.getString("")
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
//              text = stringResource(R.string.title_records_criteria),
              text = "Cell Info",
              style = MaterialTheme.typography.titleLarge,
            )
            Icon(
              imageVector = FontAwesomeIcons.Regular.WindowClose,
//              contentDescription = stringResource(R.string.desc_icon_dialog_close),
              contentDescription = "close",
              modifier =
                Modifier
                  .width(32.dp)
                  .height(32.dp)
                  .clickable { toggleDialog(false) },
            )
          }
          // form
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
                value = cfg.ulEarfcn.toString(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                onValueChange = {
                  cfg = cfg.copy(ulEarfcn = it.toInt())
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
                value = cfg.dlEarfcn.toString(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                onValueChange = {
                  cfg = cfg.copy(dlEarfcn = it.toInt())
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
                style = MaterialTheme.typography.titleLarge,
              )
              BandwidthSelect(cfg.bandwidth) { cfg = cfgInfo.copy(bandwidth = it) }
            }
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
            BandSelect(cfg.band) { cfg = cfgInfo.copy(band = it) }
          }

          // action buttons
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(
              onClick = { cfg = cfgInfo },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
//              Text(stringResource(R.string.action_reset))
              Text("Reset")
            }
            TextButton(
              onClick = {
                updateConfig(cfg)
                toggleDialog(false)
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
//              Text(text = stringResource(R.string.action_apply))
              Text("Apply")
            }
          }
        }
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
