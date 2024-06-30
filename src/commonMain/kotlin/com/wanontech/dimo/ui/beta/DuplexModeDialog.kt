package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Column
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
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageSysModeCfg
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_fdd
import com.wanontech.dimo.resources.enum_tdd
import com.wanontech.dimo.resources.label_sys_mode
import com.wanontech.dimo.resources.prompt_sys_mode
import com.wanontech.dimo.resources.title_sys_mode
import com.wanontech.dimo.ui.components.FormDialog
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuplexModeDialog(
  module: Module.ModuleBeta,
  modifier: Modifier = Modifier,
  enqueue: (MessageBeta) -> Unit = {},
) {
  val sysMode: MessageSysModeCfg.SysMode =
    when (module.sysMode) {
      SysMode.TDD -> MessageSysModeCfg.SysMode.TDD
      SysMode.FDD -> MessageSysModeCfg.SysMode.FDD
      else -> MessageSysModeCfg.SysMode.HW
    }
  var current by remember(sysMode) { mutableStateOf(sysMode) }
  val showDialog = remember { MutableTransitionState(false) }

  TextButton(
    { showDialog.targetState = true },
    modifier = modifier,
    enabled = module.configurable,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = stringResource(module.sysMode.stringRes()),
        color =
          if (module.active) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.outline
          },
        style = MaterialTheme.typography.titleLarge,
        fontFamily = FontFamily.SansSerif,
      )
    }
  }

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_sys_mode),
      initial = sysMode,
      action = { enqueue(MessageSysModeCfg(current)) },
      cancel = { showDialog.targetState = false },
      modifier = modifier,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_sys_mode),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        Checkbox(
          checked = current == MessageSysModeCfg.SysMode.TDD,
          onCheckedChange = { current = MessageSysModeCfg.SysMode.TDD },
        )
        Text(text = stringResource(Res.string.enum_tdd))
        Checkbox(
          checked = current == MessageSysModeCfg.SysMode.FDD,
          onCheckedChange = { current = MessageSysModeCfg.SysMode.FDD },
        )
        Text(text = stringResource(Res.string.enum_fdd))
      }
      Row {
        Text(text = stringResource(Res.string.prompt_sys_mode))
      }
    }
  }
}
