package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFactoryConfig
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvRebootEnb
import compose.icons.TablerIcons
import compose.icons.tablericons.ReceiptOff

@Composable
fun DebugMessagesMenu(
  module: Module,
  enqueue: (MessageContent) -> Unit,
  updateModule: (Module) -> Unit,
  disableDebug: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.wrapContentSize(Alignment.TopStart),
  ) {
    IconButton(
      onClick = { expanded = true },
      enabled = module.active,
    ) {
      Icon(Icons.Default.MoreVert, contentDescription = null)
    }
    AnimatedVisibility(expanded) {
      DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = Modifier,
      ) {
        listOf(
          RecvPktType.RecvPollBand,
          RecvPktType.RecvRfPara,
          RecvPktType.RecvFunctionPara,
//        RecvPktType.RecvWorkModeConfig,
          RecvPktType.RecvUpdateImsiLib,
          RecvPktType.RecvAlignGps,
          RecvPktType.RecvGetPaLnaInfo,
          RecvPktType.RecvAutoConfig,
        ).forEach {
          MessageNowParaMenuItem(it) { mc ->
            enqueue(mc)
            updateModule(Module.ModuleDummy)
            expanded = false
          }
        }

        HorizontalDivider()

        listOf(
          MessageAlpha(RecvPktType.RecvRebootEnb, MessageRecvRebootEnb()),
          MessageAlpha(RecvPktType.RecvFactoryConfig, MessageRecvFactoryConfig()),
        ).forEach {
          MessageMenuItem(it) { mc ->
            enqueue(mc)
            expanded = false
          }
        }

        HorizontalDivider()

        DropdownMenuItem(
          text = { Text("Disable Debug") },
          onClick = disableDebug,
          leadingIcon = {
            Icon(imageVector = TablerIcons.ReceiptOff, contentDescription = null)
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalStdlibApi::class)
@Composable
fun MessageNowParaMenuItem(
  type: RecvPktType,
  enqueue: (MessageContent) -> Unit,
) {
  DropdownMenuItem(
    text = { Text("NowPara(${type.name})") },
    onClick = {
      enqueue(
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = type),
        ),
      )
    },
    leadingIcon = {
      Text(
        text = "0x" + type.code().toHexString().takeLast(2),
        modifier =
          Modifier.background(
            color = MaterialTheme.colorScheme.inverseSurface,
            shape = RectangleShape,
          )
            .padding(2.dp),
        color = MaterialTheme.colorScheme.inverseOnSurface,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
      )
    },
  )
}

@OptIn(ExperimentalStdlibApi::class)
@Composable
fun MessageMenuItem(
  msg: MessageAlpha,
  enqueue: (MessageContent) -> Unit,
) {
  val type = msg.header.type as RecvPktType
  DropdownMenuItem(
    text = { Text(type.name) },
    onClick = { enqueue(msg) },
    leadingIcon = {
      Text(
        text = "0x" + type.code().toHexString().takeLast(2),
        modifier =
          Modifier.background(
            color = MaterialTheme.colorScheme.inverseSurface,
            shape = RectangleShape,
          )
            .padding(2.dp),
        color = MaterialTheme.colorScheme.inverseOnSurface,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
      )
    },
  )
}
