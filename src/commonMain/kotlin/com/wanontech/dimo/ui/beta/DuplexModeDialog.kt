package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageSysModeCfg
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_fdd
import com.wanontech.dimo.resources.enum_tdd
import com.wanontech.dimo.resources.event_cfg_sys_mode
import com.wanontech.dimo.resources.label_sys_mode
import com.wanontech.dimo.resources.prompt_sys_mode
import com.wanontech.dimo.resources.title_sys_mode
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUpdatePolling
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Types
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuplexModeDialog(
  board: Board.BoardBeta,
  modifier: Modifier = Modifier,
) {
  val eventsHolder = LocalEventsHolder.current
  val updatePolling = LocalUpdatePolling.current
  val enqueue = LocalEnqueue.current

  val sysMode: MessageSysModeCfg.SysMode =
    when (board.sysMode) {
      SysMode.TDD -> MessageSysModeCfg.SysMode.TDD
      SysMode.FDD -> MessageSysModeCfg.SysMode.FDD
      else -> MessageSysModeCfg.SysMode.HW
    }
  var current by remember(sysMode) { mutableStateOf(sysMode) }
  val showDialog = remember { MutableTransitionState(false) }

  Text(
    text = stringResource(board.sysMode.stringRes()),
    color = if (board.active) Colors.Dark.active else Colors.Dark.disabled,
    style = Types.hud,
    fontFamily = FontFamily.SansSerif,
    modifier = modifier.clickable(enabled = board.configurable) { showDialog.targetState = true },
  )

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_sys_mode),
      initial = sysMode,
      action = {
        if (current != sysMode) {
          enqueue(MessageSysModeCfg(current))
          updatePolling(PollingState.PollingStatus.Off)
          eventsHolder.post(
            level = Event.Level.Info,
            message = Res.string.event_cfg_sys_mode,
            mode = Event.Mode.Silent,
          )
        }
      },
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
