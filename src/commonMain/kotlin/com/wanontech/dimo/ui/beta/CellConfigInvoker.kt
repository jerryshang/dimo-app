package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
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
import androidx.compose.material3.MenuAnchorType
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
import com.wanontech.dimo.Event
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.Bandwidth
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.POLLING_INTERVAL_SECS
import com.wanontech.dimo.module.beta.ServingCellCfgInfo
import com.wanontech.dimo.module.beta.SysArfcn
import com.wanontech.dimo.module.beta.lmt.MessageGetArfcn
import com.wanontech.dimo.module.beta.lmt.MessageSecondaryPlmnSet
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnCfg
import com.wanontech.dimo.module.beta.plmn
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_polling_stopped
import com.wanontech.dimo.resources.event_sent_secondary_plmns_set
import com.wanontech.dimo.resources.label_arfcn
import com.wanontech.dimo.resources.label_arfcns
import com.wanontech.dimo.resources.label_band
import com.wanontech.dimo.resources.label_bandwidth
import com.wanontech.dimo.resources.label_dlearfcn
import com.wanontech.dimo.resources.label_ulearfcn
import com.wanontech.dimo.resources.prompt_bands_polling
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.shared.InputField
import com.wanontech.dimo.ui.shared.InputFields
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
  val eventsHolder = LocalEventsHolder.current

  val showDialog = remember { MutableTransitionState(false) }

  IconButton({
    enqueue(MessageGetArfcn())
    showDialog.targetState = true
  }, enabled = module.configurable) {
    Icon(
      imageVector = TablerIcons.Adjustments,
      contentDescription = "cell",
      modifier = Modifier.size(24.dp),
      tint =
        if (module.active) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.outline
        },
    )
  }

  var snapshotConfig by remember(module.cellCfg) {
    mutableStateOf(
      module.cellCfg ?: ServingCellCfgInfo(),
    )
  }

  var arfcnInputsList by remember(module.sysMode, prefs.module.earfcns) {
    mutableStateOf(
      (prefs.module.earfcns[module.sysMode.mode] ?: listOf()).map { arfcn ->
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
//              InputField(
//                name = "plmn",
//                value = arfcn.plmn,
//                rule = { true },
//                fromString = { it },
//                toString = { it },
//              ),
            ).associateBy { it.name },
          rule = { true },
        )
      },
    )
  }

  // status on -> pause does not trigger changes
  var snapshotPollingStatus by remember(pollingState.status.active()) { mutableStateOf(pollingState.status) }

  AnimatedVisibility(showDialog, exit = ExitTransition.None) {
    FormDialog(
      title = stringResource(Res.string.title_config),
      initial = snapshotConfig,
      action = {
        showDialog.targetState = false

        eventsHolder.post(
          level = Event.Level.Info,
          message = Res.string.event_sent_secondary_plmns_set,
          module.sysMode.plmn().second,
        )
        enqueue(MessageSecondaryPlmnSet(listOf(module.sysMode.plmn().second)))

        val arfcns =
          arfcnInputsList
            .map {
              SysArfcn(
                ulEarfcn = it.holder["ulearfcn"]?.value() as Int,
                dlEarfcn = it.holder["dlearfcn"]?.value() as Int,
                plmn = module.sysMode.plmn().first,
                band = it.holder["band"]?.value() as Band,
              )
            }.filterNot { it.band == Band.Unspecified }
        updatePrefs(
          prefs.copy(
            module =
              prefs.module.copy(
                earfcns = prefs.module.earfcns + (module.sysMode.mode to arfcns),
              ),
          ),
        )
        if (snapshotPollingStatus.active() && arfcns.isNotEmpty()) {
//          eventsHolder.post(
//            Event.Type.Info,
//            Res.string.event_polling_started,
//          )
          updatePollingState(PollingState.PollingStatus.On)
        } else {
          eventsHolder.post(
            Event.Level.Info,
            Res.string.event_polling_stopped,
            snapshotConfig.dlEarfcn,
          )
          // force set the arfcn back
          enqueue(
            MessageSysArfcnCfg(
              ServingCellCfgInfo().copy(
                ulEarfcn = snapshotConfig.ulEarfcn,
                dlEarfcn = snapshotConfig.dlEarfcn,
                band = snapshotConfig.band,
                bandwidth = snapshotConfig.bandwidth,
                plmn = module.sysMode.plmn().first,
              ),
            ),
          )
          updatePollingState(PollingState.PollingStatus.Off)
          snapshotPollingStatus = PollingState.PollingStatus.Off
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
        BandwidthSelect(snapshotConfig.bandwidth) {
          snapshotConfig = snapshotConfig.copy(bandwidth = it)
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
          enabled = !snapshotPollingStatus.active(),
          duplexMode = module.sysMode.mode,
          selected = snapshotConfig.band,
          modifier = Modifier.requiredWidth(120.dp),
        ) {
          snapshotConfig = snapshotConfig.copy(band = it)
        }
        OutlinedTextField(
          enabled = !snapshotPollingStatus.active(),
          value = snapshotConfig.dlEarfcn.toString(),
          onValueChange = {
            if (it.isNotBlank()) {
              snapshotConfig =
                snapshotConfig.copy(
                  dlEarfcn = it.toInt(),
                  ulEarfcn = if (DuplexMode.FDD == module.sysMode.mode) it.toInt() + 18_000 else 255,
                )
            }
          },
          modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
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
          enabled = !snapshotPollingStatus.active(),
          value = if (DuplexMode.FDD == module.sysMode.mode) snapshotConfig.ulEarfcn.toString() else "255",
          onValueChange = {},
          modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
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
//        OutlinedTextField(
//          enabled = !snapshotPollingStatus.active(),
//          value = snapshotConfig.plmn,
//          onValueChange = {
//            snapshotConfig = snapshotConfig.copy(plmn = it)
//          },
//          modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
//          label = {
//            Text(
//              text = stringResource(Res.string.label_plmn),
//              style = MaterialTheme.typography.labelSmall,
//            )
//          },
//          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//          singleLine = true,
//        )
      }

      // polling bands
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
            checked = snapshotPollingStatus.active(),
            onCheckedChange = { checked ->
              if (!checked) {
                snapshotPollingStatus = PollingState.PollingStatus.Off
              } else {
                if (!snapshotPollingStatus.active()) {
                  snapshotPollingStatus = PollingState.PollingStatus.On
                }
              }
            },
            modifier = Modifier.padding(horizontal = 8.dp),
          )
          Text(
            text = stringResource(Res.string.prompt_bands_polling, POLLING_INTERVAL_SECS),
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
              enabled = snapshotPollingStatus.active(),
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

@Suppress("UNCHECKED_CAST")
inline fun <reified T> Map<String, InputField<out Any>>.getTyped(key: String): InputField<T> = this[key] as InputField<T>

@Composable
private fun ArfcnInputs(
  duplexMode: DuplexMode,
  fields: InputFields,
  enabled: Boolean,
  updateField: (String, String) -> Unit,
) {
  val fieldBand: InputField<Band> = fields.holder.getTyped("band")
  val fieldDlearfcn: InputField<Int> = fields.holder.getTyped("dlearfcn")
  val fieldUlearfcn: InputField<Int> = fields.holder.getTyped("ulearfcn")
//  val fieldPlmn: InputField<String> = fields.holder.getTyped("plmn")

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
          (
            if (DuplexMode.FDD == duplexMode) {
              ("0" + it.filter(Char::isDigit)).toInt() + 18_000
            } else {
              255
            }
          ).toString(),
        )
      },
      modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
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
      modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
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

//    OutlinedTextField(
//      value = fieldPlmn.value,
//      onValueChange = {
//        updateField("plmn", it)
//      },
//      modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
//      enabled = enabled,
//      label = {
//        Text(
//          text = stringResource(Res.string.label_plmn),
//          style = MaterialTheme.typography.labelSmall,
//        )
//      },
//      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//      singleLine = true,
//    )

    IconButton(
      {
        updateField("band", Band.Unspecified.name)
        updateField("dlearfcn", "0")
        updateField("ulearfcn", "0")
//        updateField("plmn", "")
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
        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true),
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
        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, enabled),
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
