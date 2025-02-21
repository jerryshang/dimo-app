package com.wanontech.dimo.ui.beta

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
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
import com.wanontech.dimo.resources.prompt_switch_sys_mode
import com.wanontech.dimo.resources.prompt_sys_mode
import com.wanontech.dimo.resources.title_switch_sys_mode
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUpdatePolling
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Types
import dev.tireless.meh.FormModal
import dev.tireless.meh.Radio
import dev.tireless.meh.RadioLayout
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.sizeModalFit
import io.github.aakira.napier.Napier
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuplexModeInvoker(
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

  FormModal(
    visible = showDialog.targetState,
    title = stringResource(Res.string.title_switch_sys_mode),
    label = stringResource(Res.string.prompt_switch_sys_mode),
    onDismiss = { showDialog.targetState = false },
    onConfirm = {
      Napier.i("current: $current, sysmode: $sysMode")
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
    innerScroll = true,
    modifier = Modifier.width(sizeModalFit),
  ) {
    Radio(
      value = current.ordinal,
      onValueChange = { current = MessageSysModeCfg.SysMode.entries.toTypedArray()[it] },
      values =
        listOf(
          stringResource(Res.string.enum_tdd),
          stringResource(Res.string.enum_fdd),
        ),
      label = stringResource(Res.string.label_sys_mode),
      helper = stringResource(Res.string.prompt_sys_mode),
      layout = RadioLayout.Horizontal,
      modifier = Modifier.padding(horizontal = Spacing.spacing05.dp),
    )
  }
}
