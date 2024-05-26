package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageSysModeCfg
import com.wanontech.dimo.ui.FormDialog

@Composable
fun DuplexModeDialog(
  mode: SysMode,
  modifier: Modifier = Modifier,
  enqueue: (MessageBeta) -> Unit = {},
) {
  val sysMode: MessageSysModeCfg.SysMode =
    when (mode) {
      SysMode.TDD -> MessageSysModeCfg.SysMode.TDD
      SysMode.FDD -> MessageSysModeCfg.SysMode.FDD
      else -> MessageSysModeCfg.SysMode.HW
    }
  var current by remember(sysMode) { mutableStateOf(sysMode) }
  val showDialog = remember { MutableTransitionState(false) }

  TextButton({ showDialog.targetState = true }, modifier = modifier) {
    Text(
      text = mode.name,
      color = MaterialTheme.colorScheme.onPrimary,
      style = MaterialTheme.typography.titleSmall,
      fontFamily = FontFamily.SansSerif,
    )
  }

  AnimatedVisibility(showDialog) {
    FormDialog(
      "Sys Mode",
      sysMode,
      action = { enqueue(MessageSysModeCfg(current)) },
      cancel = { showDialog.targetState = false },
      modifier = modifier,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
//              text = stringResource(R.string.label_records_criteria_imsi),
          text = "Sys Mode",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        Checkbox(
          checked = current == MessageSysModeCfg.SysMode.TDD,
          onCheckedChange = { current = MessageSysModeCfg.SysMode.TDD },
        )
        Text(text = "TDD")
        Checkbox(
          checked = current == MessageSysModeCfg.SysMode.FDD,
          onCheckedChange = { current = MessageSysModeCfg.SysMode.FDD },
        )
        Text(text = "FDD")
      }
      Row {
        Text(
          text =
            "Attention: The device will reboot if the sysmode successful changed. " +
              "You might need to re-configure station work mode, and/or the blacklist. ",
        )
      }
    }
  }
}
