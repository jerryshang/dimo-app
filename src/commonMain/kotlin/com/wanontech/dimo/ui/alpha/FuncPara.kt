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
import com.wanontech.dimo.ui.FormDialog
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.Microchip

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
      imageVector = FontAwesomeIcons.Solid.Microchip,
      "fetch settings",
      modifier = Modifier.size(24.dp),
    )
  }

  AnimatedVisibility(showDialog) {
    var dirty by remember { mutableStateOf(para) }
    FormDialog(
      "Work Config",
      para,
      toggle = { showDialog.targetState = it },
      action = {
        enqueue(MessageAlpha(RecvPktType.RecvFunctionPara, dirty))
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) { oldValue, updateValue ->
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
          value = dirty.mcc,
          onValueChange = {
            dirty = dirty.copy(mcc = it)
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
          value = dirty.mnc,
          onValueChange = {
            dirty = dirty.copy(mnc = it)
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
          selected = dirty.controlRange == MessageRecvFunctionPara.ControlRange.Blacklist,
          onClick = {
            dirty = dirty.copy(controlRange = MessageRecvFunctionPara.ControlRange.Blacklist)
          },
        )
        Text(text = "Blacklist")
        RadioButton(
          selected = dirty.controlRange == MessageRecvFunctionPara.ControlRange.All,
          onClick = {
            dirty = dirty.copy(controlRange = MessageRecvFunctionPara.ControlRange.All)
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
            modifier = Modifier.menuAnchor(),
            readOnly = true,
            value = dirty.controlMode.note,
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
                  dirty = dirty.copy(controlMode = selectionOption)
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
          enabled = dirty.controlMode == MessageRecvFunctionPara.ControlMode.Periodic,
          value = dirty.peri.toString(),
          onValueChange = {
            dirty =
              if (it.isNotBlank()) {
                dirty.copy(peri = it.toInt())
              } else {
                dirty.copy(peri = 0)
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
          selected = !dirty.start,
          onClick = {
            dirty = dirty.copy(start = false)
          },
        )
        Text(text = "Waiting for RF")
        RadioButton(
          selected = dirty.start,
          onClick = {
            dirty = dirty.copy(start = true)
          },
        )
        Text(text = "Auto start")
      }
    }
  }
}
