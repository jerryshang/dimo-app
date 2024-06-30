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
import com.wanontech.dimo.module.PollingState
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
import com.wanontech.dimo.resources.label_ulearfcn
import com.wanontech.dimo.resources.prompt_rotation
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.shared.InputField
import com.wanontech.dimo.ui.shared.InputFields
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
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }

  IconButton({
    enqueue(MessageGetArfcn())
    showDialog.targetState = true
  }, enabled = module.configurable) {
    Icon(
      imageVector = TablerIcons.Adjustments,
      "cell",
      modifier = Modifier.size(24.dp),
      tint =
        if (module.active) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.outline
        },
    )
  }

  var current by remember(module.cellCfg) { mutableStateOf(module.cellCfg ?: ServingCellCfgInfo()) }
  var arfcnInputsList by remember(prefs.module.arfcns) {
    mutableStateOf(
      prefs.module.arfcns.map { arfcn ->
        InputFields(
          holder =
            listOf(
              InputField(
                name = "band",
                value = arfcn.band.note,
                rule = { it != Band.Unspecified },
                fromString = { Band.of(it) ?: Band.Unspecified },
                toString = Band::note,
              ),
              InputField(
                name = "ulearfcn",
                value = arfcn.ulEarfcn.toString(),
                rule = { true },
                fromString = { it.filter(Char::isDigit).padStart(1, '0').toInt() },
                toString = { it.toString() },
              ),
              InputField(
                name = "dlearfcn",
                value = arfcn.dlEarfcn.toString(),
                rule = { true },
                fromString = { it.filter(Char::isDigit).padStart(1, '0').toInt() },
                toString = { it.toString() },
              ),
              InputField(
                name = "plmn",
                value = arfcn.plmn,
                rule = { true },
                fromString = { it },
                toString = { it },
              ),
            ).associateBy { it.name },
          rule = { true },
        )
      },
    )
  }

  var currentPollingStatus by remember(pollingState.status.active()) { mutableStateOf(pollingState.status) }

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_config),
      initial = current,
      action = {
        showDialog.targetState = false
        log("CellConfigInvoker.action", "polling: $currentPollingStatus")
        if (prefs.experimental.enableEngineering && currentPollingStatus.active()) {
          updatePrefs(
            prefs.copy(
              module =
                prefs.module.copy(
                  arfcns =
                    arfcnInputsList.map {
                      SysArfcn(
                        ulEarfcn = it.holder["ulearfcn"]?.value() as Int,
                        dlEarfcn = it.holder["dlearfcn"]?.value() as Int,
                        plmn = it.holder["plmn"]?.value() as String,
                        band = it.holder["band"]?.value() as Band,
                      )
                    },
                ),
            ),
          )
          updatePollingState(PollingState.PollingStatus.On)
        } else {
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
          updatePollingState(PollingState.PollingStatus.Off)
        }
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
          duplexMode = module.sysMode.mode,
          selected = current.band,
          enabled = true,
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
          readOnly = true,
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
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(Res.string.label_arfcns),
            modifier = Modifier.requiredWidth(120.dp),
            style = MaterialTheme.typography.titleMedium,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
              checked = currentPollingStatus.active(),
              onCheckedChange = { checked ->
                if (!checked) {
//                  updatePrefs(prefs.copy())
                  currentPollingStatus = PollingState.PollingStatus.Off
                } else {
                  if (!currentPollingStatus.active()) {
                    currentPollingStatus = PollingState.PollingStatus.On
                  }
                }
              },
              modifier = Modifier.padding(horizontal = 8.dp),
            )
            Text(
              text = stringResource(Res.string.prompt_rotation),
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Text(
            text = "",
            modifier = Modifier.requiredWidth(120.dp),
            style = MaterialTheme.typography.titleMedium,
          )

          Column {
            arfcnInputsList.forEachIndexed { idx, fields ->
              ArfcnInputs(
                duplexMode = module.sysMode.mode,
                fields = fields,
                enabled = currentPollingStatus.active(),
              ) { name, value ->
                arfcnInputsList =
                  arfcnInputsList.mapIndexed { index, arfcnInputs ->
                    if (idx == index) {
                      arfcnInputs.copy(
                        holder =
                          arfcnInputs.holder.mapValues { e ->
                            if (e.key == name) {
                              e.value.copy(value = value)
                            } else {
                              e.value
                            }
                          },
                      )
                    } else {
                      arfcnInputs
                    }
                  }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ArfcnInputs(
  duplexMode: DuplexMode,
  fields: InputFields,
  enabled: Boolean,
  updateField: (String, String) -> Unit,
) {
  val fieldBand = fields.holder["band"]!! as InputField<Band>
  val fieldDlearfcn = fields.holder["dlearfcn"]!! as InputField<Int>
  val fieldUlearfcn = fields.holder["ulearfcn"]!! as InputField<Int>
  val fieldPlmn = fields.holder["plmn"]!! as InputField<String>

  Row(verticalAlignment = Alignment.CenterVertically) {
    BandSelect(
      duplexMode = duplexMode,
      selected = fieldBand.fromString(fieldBand.value)!!,
      enabled = enabled,
      modifier = Modifier.requiredWidth(120.dp),
    ) {
      updateField("band", it.toString())
    }

    OutlinedTextField(
      value = fieldDlearfcn.value,
      onValueChange = {
        updateField("dlearfcn", it)
        updateField(
          "ulearfcn",
          (if (DuplexMode.FDD == duplexMode) ("0" + it.filter(Char::isDigit)).toInt() + 18_000 else 255).toString(),
        )
      },
      modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
      enabled = enabled,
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
      value = fieldUlearfcn.value,
      onValueChange = {},
      modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
      label = {
        Text(
          text = stringResource(Res.string.label_ulearfcn),
          style = MaterialTheme.typography.labelSmall,
        )
      },
      enabled = enabled,
      readOnly = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
    )

    OutlinedTextField(
      value = fieldPlmn.value,
      onValueChange = {
        updateField("plmn", it)
      },
      modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
      enabled = enabled,
      label = {
        Text(
          text = stringResource(Res.string.label_plmn),
          style = MaterialTheme.typography.labelSmall,
        )
      },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
    )

    IconButton(
      {
        updateField("band", Band.Unspecified.name)
        updateField("dlearfcn", "0")
        updateField("ulearfcn", "0")
        updateField("plmn", "")
      },
      modifier = Modifier,
      enabled = enabled,
    ) {
      Icon(
        imageVector = TablerIcons.Trash,
        "reset",
        modifier = Modifier.size(24.dp),
      )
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
  duplexMode: DuplexMode,
  selected: Band,
  enabled: Boolean,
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
        enabled = enabled,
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
        Band.selectable().filter { it.mode == duplexMode }.forEach {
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
