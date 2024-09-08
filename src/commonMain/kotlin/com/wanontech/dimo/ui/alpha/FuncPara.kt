package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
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
import androidx.compose.material3.RadioButton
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
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.ui.components.FormDialog
import compose.icons.TablerIcons
import compose.icons.tablericons.DeviceMobile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuncPara(
  para: MessageRecvFunctionPara,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton({
    showDialog.targetState = true
    enqueue(
      MessageAlpha(
        RecvPktType.RecvNowPara,
        MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
      ),
    )
  }) {
    Icon(
      imageVector = TablerIcons.DeviceMobile,
      "function para",
      modifier = Modifier.size(24.dp),
    )
  }

  var current by remember { mutableStateOf(para) }
  AnimatedVisibility(showDialog) {
    FormDialog(
      "Work Config",
      para,
      action = {
        enqueue(MessageAlpha(RecvPktType.RecvFunctionPara, current))
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "MCC",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = current.mcc,
          onValueChange = {
            current = current.copy(mcc = it)
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = "460")
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "MNC",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = current.mnc,
          onValueChange = {
            current = current.copy(mnc = it)
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = "移动：00/02/07；联通：01/06；电信：03/05/11")
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Control Range",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        RadioButton(
          selected = current.controlRange == MessageRecvFunctionPara.ControlRange.Blacklist,
          onClick = {
            current = current.copy(controlRange = MessageRecvFunctionPara.ControlRange.Blacklist)
          },
        )
        Text(text = "Blacklist")
        RadioButton(
          selected = current.controlRange == MessageRecvFunctionPara.ControlRange.All,
          onClick = {
            current = current.copy(controlRange = MessageRecvFunctionPara.ControlRange.All)
          },
        )
        Text(text = "All")
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Control Mode",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        var expanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
          expanded = expanded,
          onExpandedChange = { expanded = !expanded },
        ) {
          TextField(
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true),
            readOnly = true,
            value = current.controlMode.note,
            onValueChange = {},
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.extraSmall,
          )
          ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
          ) {
            MessageRecvFunctionPara.ControlMode.entries.forEach { selectionOption ->
              DropdownMenuItem(
                text = { Text(text = selectionOption.note) },
                onClick = {
                  expanded = false
                  current = current.copy(controlMode = selectionOption)
                },
                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
              )
            }
          }
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Period",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          enabled = current.controlMode == MessageRecvFunctionPara.ControlMode.Periodic,
          value = current.peri.toString(),
          onValueChange = {
            current =
              if (it.isNotBlank()) {
                current.copy(peri = it.toInt())
              } else {
                current.copy(peri = 0)
              }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Start",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        RadioButton(
          selected = !current.start,
          onClick = {
            current = current.copy(start = false)
          },
        )
        Text(text = "Waiting for RF")
        RadioButton(
          selected = current.start,
          onClick = {
            current = current.copy(start = true)
          },
        )
        Text(text = "Auto start")
      }
    }
  }
}
