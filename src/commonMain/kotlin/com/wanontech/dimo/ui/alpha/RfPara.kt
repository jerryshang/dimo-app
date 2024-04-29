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
import com.wanontech.dimo.BANDS
import com.wanontech.dimo.DOWNLINK_EARFCN
import com.wanontech.dimo.DOWNLINK_EARFCN_COMMON
import com.wanontech.dimo.UPLINK_EARFCN
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.ALPHA_BANDS
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.ui.FormDialog
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.AngleDoubleDown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RfPara(
  duplexMode: DuplexMode,
  para: MessageRecvRfPara,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton({
    showDialog.targetState = true
    enqueue(
      MessageAlpha(
        RecvPktType.RecvNowPara,
        MessageRecvNowPara(nowType = RecvPktType.RecvRfPara),
      ),
    )
    enqueue(
      MessageAlpha(
        RecvPktType.RecvNowPara,
        MessageRecvNowPara(nowType = RecvPktType.RecvPollBand),
      ),
    )
  }) {
    Icon(
      imageVector = FontAwesomeIcons.Solid.AngleDoubleDown,
      "fetch settings",
      modifier = Modifier.size(24.dp),
    )
  }

  AnimatedVisibility(showDialog) {
    var dirty by remember { mutableStateOf(para) }
    FormDialog(
      "Cell Config",
      para,
      toggle = { showDialog.targetState = it },
      action = {
        enqueue(MessageAlpha(RecvPktType.RecvRfPara, dirty))
        enqueue(
          MessageAlpha(
            RecvPktType.RecvPollBand,
            MessageRecvPollBand(
              interBandPollCfgs =
                listOf(
                  MessageRecvPollBand.InterBandPollCfg(
                    dirty.eutraBand,
                    listOf(dirty.dlEarfcn),
                  ),
                ),
            ),
          ),
        )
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
          text = "Rf Enabled",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        RadioButton(selected = dirty.rfEnable, onClick = {
          dirty = dirty.copy(rfEnable = true)
        })
        Text(text = "On")
        RadioButton(selected = !dirty.rfEnable, onClick = {
          dirty = dirty.copy(rfEnable = false)
        })
        Text(text = "Off")
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Band",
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
            value = dirty.eutraBand.note,
            onValueChange = {},
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.extraSmall,
          )
          ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
          ) {
            (ALPHA_BANDS intersect (BANDS[duplexMode] ?: setOf())).forEach { selectionOption ->
              DropdownMenuItem(
                text = { Text(text = selectionOption.note) },
                onClick = {
                  expanded = false
                  dirty = dirty.copy(eutraBand = selectionOption)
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
          text = "Downlink Earfcn",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = dirty.dlEarfcn.toString(),
          onValueChange = {
            dirty =
              if (it.isNotBlank()) {
                dirty.copy(
                  dlEarfcn = it.toInt(),
                  ulEarfcn = it.toInt() + (if (duplexMode == DuplexMode.FDD) 18_000 else 0),
                )
              } else {
                dirty.copy(
                  dlEarfcn = 0,
                  ulEarfcn = if (duplexMode == DuplexMode.FDD) 18_000 else 0,
                )
              }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(
          text =
            (DOWNLINK_EARFCN[dirty.eutraBand]?.let { "${it.first}~${it.last}" } ?: "") +
              ": " +
              (DOWNLINK_EARFCN_COMMON[dirty.eutraBand]?.joinToString() ?: ""),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Uplink Earfcn",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          readOnly = true,
          value = dirty.ulEarfcn.toString(),
          onValueChange = {
//            dirty = dirty.copy(ulEarfcn = it.toInt())
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = UPLINK_EARFCN[dirty.eutraBand]?.let { "${it.first} ~ ${it.last}" } ?: "")
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Attenuation TX1",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = dirty.tx1PowerAttenuation.toString(),
          onValueChange = {
            dirty = dirty.copy(tx1PowerAttenuation = it.toInt())
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = "-20~70")
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Attenuation TX2",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = dirty.tx2PowerAttenuation.toString(),
          onValueChange = {
            if (it.isNotBlank()) {
              dirty = dirty.copy(tx2PowerAttenuation = it.toInt())
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = "-20~70")
      }
    }
  }
}
