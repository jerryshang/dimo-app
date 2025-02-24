package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.beta.BandPowerDecrease
import com.wanontech.dimo.module.beta.MessageTypeLmt
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfgQuery
import com.wanontech.dimo.module.beta.lmt.MessageMultiBandPowerDecreaseCfg
import com.wanontech.dimo.module.beta.lmt.MessageMultiBandPowerDecreaseQuery
import com.wanontech.dimo.module.beta.lmt.MessageSecondaryPlmnsQuery
import com.wanontech.dimo.module.beta.lmt.MessageSelfCfgArfcnQuery
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_sent_query_power_defs
import com.wanontech.dimo.resources.label_power_defs
import com.wanontech.dimo.resources.title_power
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.components.FormDialog
import dev.tireless.meh.GapSize
import dev.tireless.meh.Text
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
fun DebugMenu(
  board: Board.BoardBeta,
  modifier: Modifier = Modifier,
) {
  val enqueue = LocalEnqueue.current

  var expanded by remember { mutableStateOf(false) }
  val showDialog = remember { MutableTransitionState(false) }

  Box(
    modifier = modifier.wrapContentSize(Alignment.TopStart),
  ) {
    ToggleIconButton(
      onClick = { expanded = !expanded },
      state = expanded,
      enabled = board.active,
      iconSize = IconSize.Small,
      gap = GapSize.Compact,
      on = true to "caret--down",
      off = false to "caret--left",
    )
  }
  AnimatedVisibility(expanded) {
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      offset = DpOffset(x = ControlSize.Medium.dp, y = 0.dp),
      modifier = Modifier,
    ) {
      PowerDecreaseDefMenuItem(
        enqueue = enqueue,
        onClick = { expanded = false },
        showDialog = { showDialog.targetState = true },
      )
      mapOf(
        MessageTypeLmt.LmtToEnbMeasUeCfgQuery to MessageMeasUeCfgQuery(),
        MessageTypeLmt.LmtToEnbSelfCfgArfcnQuery to MessageSelfCfgArfcnQuery(),
        MessageTypeLmt.LmtToEnbSecondaryPlmnsQuery to MessageSecondaryPlmnsQuery(),
      ).forEach {
        MessageMenuItem(it.key) {
          enqueue(it.value)
          expanded = false
        }
      }
    }
  }

  AnimatedVisibility(showDialog) {
    PowerDecreaseCfgEdit(
      board = board,
      enqueue = enqueue,
      hideDialog = { showDialog.targetState = false },
    )
  }
}

@OptIn(ExperimentalStdlibApi::class)
@Composable
fun MessageMenuItem(
  type: MessageTypeLmt,
  onClick: () -> Unit,
) {
  DropdownMenuItem(
    text = { Text(text = stringResource(type.stringRes())) },
    onClick = onClick,
    leadingIcon = {
      Text(
        text = "0x" + type.code().toHexString().takeLast(4),
        modifier =
          Modifier
            .background(
              color = Colors.layer02,
              shape = RectangleShape,
            ).padding(2.dp),
        color = Colors.textSecondary,
        style = Typography.body01,
      )
    },
  )
}

@Composable
fun PowerDecreaseDefMenuItem(
  onClick: () -> Unit,
  enqueue: (MessageContent) -> Unit,
  showDialog: () -> Unit,
) {
  val eventsHolder = LocalEventsHolder.current

  DropdownMenuItem(
    text = { Text(text = stringResource(Res.string.label_power_defs)) },
    onClick = {
      eventsHolder.notify(message = Res.string.event_sent_query_power_defs)
      enqueue(MessageMultiBandPowerDecreaseQuery())
      showDialog()
      onClick()
    },
    leadingIcon = {
      Text(
        text = "0xFA09",
        modifier =
          Modifier
            .background(
              color = Colors.layer02,
              shape = RectangleShape,
            ).padding(2.dp),
        color = Colors.textPrimary,
        style = Typography.body01,
      )
    },
  )
}

@Composable
fun PowerDecreaseCfgEdit(
  board: Board.BoardBeta,
  enqueue: (MessageContent) -> Unit,
  hideDialog: () -> Unit,
) {
  val defaultDecreases =
    remember {
      Band.entries
        .filter { it.mode == DuplexMode.TDD || it.mode == DuplexMode.FDD }
        .map { BandPowerDecrease(it, 0, text = "0") }
    }

  var current by remember(board.powerDecreases) {
    mutableStateOf(
      defaultDecreases.map { d ->
        val decrease =
          board.powerDecreases.firstOrNull { it.band == d.band }?.powerDecrease
            ?: 0
        d.copy(
          powerDecrease = decrease,
          text = decrease.toString(),
        )
      },
    )
  }

  FormDialog(
    title = stringResource(Res.string.title_power),
    initial = current,
    action = {
      hideDialog()
      enqueue(MessageMultiBandPowerDecreaseCfg(current))
    },
    cancel = hideDialog,
    modifier = Modifier,
  ) {
    // tdd bands
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      current.filter { it.band.mode == DuplexMode.TDD }.map {
        Text(
          text = it.band.note,
          modifier = Modifier.fillMaxWidth().weight(1f),
          style = Typography.label02,
        )
      }
    }

    // power decrease
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      current.filter { it.band.mode == DuplexMode.TDD }.map { bp ->
        TextField(
          value = bp.text,
          onValueChange = { s ->
            current =
              current.map { item ->
                if ((item.band) == bp.band) {
                  item.copy(
                    powerDecrease = s.toIntOrNull() ?: item.default,
                    text = s,
                  )
                } else {
                  item
                }
              }
          },
          modifier =
            Modifier.fillMaxWidth().weight(1f).onFocusEvent { fs ->
              if (!fs.isFocused && bp.text != bp.powerDecrease.toString()) {
                current =
                  current.map { item ->
                    if ((item.band) == bp.band) {
                      item.copy(text = bp.powerDecrease.toString())
                    } else {
                      item
                    }
                  }
              }
            },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
      }
    }

    // fdd bands
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      current.filter { it.band.mode == DuplexMode.FDD }.map {
        Text(
          text = it.band.note,
          modifier = Modifier.fillMaxWidth().weight(1f),
          style = Typography.label02,
        )
      }
    }

    // power decrease
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      current.filter { it.band.mode == DuplexMode.FDD }.map { bp ->
        TextField(
          value = bp.text,
          onValueChange = { s ->
            current =
              current.map { item ->
                if ((item.band) == bp.band) {
                  item.copy(
                    powerDecrease = s.toIntOrNull() ?: item.default,
                    text = s,
                  )
                } else {
                  item
                }
              }
          },
          modifier =
            Modifier.fillMaxWidth().weight(1f).onFocusEvent { fs ->
              if (!fs.isFocused && bp.text != bp.powerDecrease.toString()) {
                current =
                  current.map { item ->
                    if ((item.band) == bp.band) {
                      item.copy(text = bp.powerDecrease.toString())
                    } else {
                      item
                    }
                  }
              }
            },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
      }
    }
  }
}
