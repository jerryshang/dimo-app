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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageSysModeCfg
import com.wanontech.dimo.ui.FormDialog

@Composable
fun DuplexMode(
  mode: SysMode,
  modifier: Modifier = Modifier,
  enqueue: (MessageBeta) -> Unit = {},
) {
  val showDialog = remember { MutableTransitionState(false) }

  TextButton({ showDialog.targetState = true }, modifier = modifier) {
    Text(text = mode.name)
  }
  AnimatedVisibility(showDialog) {
    DuplexModeDialog(
      mode = mode,
      switchMode = {
        enqueue(MessageSysModeCfg(it))
      },
      toggleDialog = {
        showDialog.targetState = false
      },
    )
  }
}

@Composable
fun DuplexModeDialog(
  mode: SysMode,
  modifier: Modifier = Modifier,
  toggleDialog: (Boolean) -> Unit = {},
  switchMode: (MessageSysModeCfg.SysMode) -> Unit = {},
) {
  val sysMode: MessageSysModeCfg.SysMode =
    when (mode) {
      SysMode.TDD -> MessageSysModeCfg.SysMode.TDD
      SysMode.FDD -> MessageSysModeCfg.SysMode.FDD
      else -> MessageSysModeCfg.SysMode.HW
    }
  FormDialog(
    "Sys Mode",
    sysMode,
    toggle = toggleDialog,
    action = switchMode,
    cancel = {},
    modifier = modifier,
  ) { oldValue, updateValue ->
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
        checked = oldValue == MessageSysModeCfg.SysMode.TDD,
        onCheckedChange = { updateValue(MessageSysModeCfg.SysMode.TDD) },
      )
      Text(text = "TDD")
      Checkbox(
        checked = oldValue == MessageSysModeCfg.SysMode.FDD,
        onCheckedChange = { updateValue(MessageSysModeCfg.SysMode.FDD) },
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
