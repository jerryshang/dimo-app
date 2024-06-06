import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Switch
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
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.Bandwidth
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.ServingCellCfgInfo
import com.wanontech.dimo.module.beta.SysArfcn
import com.wanontech.dimo.module.beta.lmt.MessageGetArfcn
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnCfg
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_arfcn
import com.wanontech.dimo.resources.label_arfcns
import com.wanontech.dimo.resources.label_band
import com.wanontech.dimo.resources.label_bandwidth
import com.wanontech.dimo.resources.label_dlearfcn
import com.wanontech.dimo.resources.label_plmn
import com.wanontech.dimo.resources.label_rotation
import com.wanontech.dimo.resources.label_ulearfcn
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.FormDialog
import com.wanontech.helper.log
import compose.icons.TablerIcons
import compose.icons.tablericons.Adjustments
import compose.icons.tablericons.Trash
import org.jetbrains.compose.resources.stringResource

@Composable
fun CellConfigInvoker(
  module: Module.ModuleBeta,
  enqueue: (MessageBeta) -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  rotation: Boolean,
  updateRotation: (Boolean) -> Unit,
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
  var currentRotation by remember(rotation) { mutableStateOf(rotation) }

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_config),
      initial = current,
      action = {
        log("CellConfigInvoker.action", "rotation: $currentRotation")
        if (prefs.experimental.enableEngineering && currentRotation) {
          updateRotation(true)
        } else {
          updateRotation(false)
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
        }
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) {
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
      // arfcn
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_arfcn),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        BandSelect(
          selected = current.band,
          modifier = Modifier.requiredWidth(120.dp),
        ) {
          current = current.copy(band = it)
        }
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
          modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
          label = {
            Text(
              text = stringResource(Res.string.label_dlearfcn),
              style = MaterialTheme.typography.labelSmall,
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        OutlinedTextField(
          value = if (DuplexMode.FDD == module.sysMode.mode) current.ulEarfcn.toString() else "255",
          onValueChange = {},
          modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
          label = {
            Text(
              text = stringResource(Res.string.label_ulearfcn),
              style = MaterialTheme.typography.labelSmall,
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        OutlinedTextField(
          value = current.plmn,
          onValueChange = {
            current = current.copy(plmn = it)
          },
          modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
          label = {
            Text(
              text = stringResource(Res.string.label_plmn),
              style = MaterialTheme.typography.labelSmall,
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
      }

      if (prefs.experimental.enableEngineering) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Text(
            text = stringResource(Res.string.label_arfcns),
            modifier = Modifier.requiredWidth(120.dp),
            style = MaterialTheme.typography.titleMedium,
          )
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Switch(
                checked = currentRotation,
                onCheckedChange = { checked -> currentRotation = checked },
                modifier = Modifier.padding(horizontal = 8.dp),
              )
              Text(
                text = stringResource(Res.string.label_rotation),
                style = MaterialTheme.typography.labelMedium,
              )
            }
            prefs.module.arfcns.forEachIndexed { idx, arfcn ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                BandSelect(
                  arfcn.band,
                  modifier = Modifier.requiredWidth(120.dp),
                ) {
                  updatePrefs(
                    prefs.copy(
                      module =
                        prefs.module.copy(
                          arfcns =
                            prefs.module.arfcns.mapIndexed { i, v ->
                              if (i == idx) {
                                v.copy(band = it)
                              } else {
                                v.copy()
                              }
                            },
                        ),
                    ),
                  )
                }
                OutlinedTextField(
                  value = arfcn.dlEarfcn.toString(),
                  onValueChange = {
                    if (it.isNotBlank()) {
                      updatePrefs(
                        prefs.copy(
                          module =
                            prefs.module.copy(
                              arfcns =
                                prefs.module.arfcns.mapIndexed { i, v ->
                                  if (i == idx) {
                                    v.copy(
                                      dlEarfcn = it.toInt(),
                                      ulEarfcn = if (DuplexMode.FDD == module.sysMode.mode) it.toInt() + 18_000 else 255,
                                    )
                                  } else {
                                    v.copy()
                                  }
                                },
                            ),
                        ),
                      )
                    }
                  },
                  modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
                  label = {
                    Text(
                      text = stringResource(Res.string.label_dlearfcn),
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                )
                OutlinedTextField(
                  value = if (DuplexMode.FDD == module.sysMode.mode) arfcn.ulEarfcn.toString() else "255",
                  onValueChange = {},
                  modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
                  label = {
                    Text(
                      text = stringResource(Res.string.label_ulearfcn),
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                )
                OutlinedTextField(
                  value = arfcn.plmn,
                  onValueChange = {
                    updatePrefs(
                      prefs.copy(
                        module =
                          prefs.module.copy(
                            arfcns =
                              prefs.module.arfcns.mapIndexed { i, v ->
                                if (i == idx) {
                                  v.copy(plmn = it)
                                } else {
                                  v.copy()
                                }
                              },
                          ),
                      ),
                    )
                  },
                  modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
                  label = {
                    Text(
                      text = stringResource(Res.string.label_plmn),
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                )

                IconButton({
                  updatePrefs(
                    prefs.copy(
                      module =
                        prefs.module.copy(
                          arfcns =
                            prefs.module.arfcns.mapIndexed { i, v ->
                              if (i == idx) {
                                SysArfcn.None
                              } else {
                                v.copy()
                              }
                            },
                        ),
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
  selected: Bandwidth,
  modifier: Modifier = Modifier,
  onSelect: (Bandwidth) -> Unit,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      OutlinedTextField(
        value = selected.note,
        onValueChange = {},
        modifier = Modifier.menuAnchor(),
        readOnly = true,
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
  modifier: Modifier = Modifier,
  onSelect: (Band) -> Unit,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      OutlinedTextField(
        value = selected.note,
        onValueChange = {},
        modifier = Modifier.menuAnchor(),
        readOnly = true,
        label = {
          Text(
            text = stringResource(Res.string.label_band),
            style = MaterialTheme.typography.labelSmall,
          )
        },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = MaterialTheme.shapes.extraSmall,
      )
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        Band.selectable().forEach {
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
