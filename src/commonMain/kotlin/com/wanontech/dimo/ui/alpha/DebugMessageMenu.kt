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
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvQueryVer
import com.wanontech.dimo.module.alpha.ap.MessageRecvRebootEnb

val officialMessages: List<String> =
  listOf(
    // // when enable rf in offical app
    // plmns
    "ffff 1500 1800 0000 010000000200000003040600020000000304060002010500",
    // poll band
    @Suppress("ktlint:standard:max-line-length")
    "ffff b200 6c00 0000 0003 0a000100000028012698000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
    // rf para
    "ffff 0700 1400 0000 0000 0001 2800 2698 2698 0002 0719 1908 0400 0400",
    // now para: func para
    "ffff0c00140000000000110000000000000000000000000000000000",
    // now para: poll band
    "ffff0c00140000000000b20000000000000000000000000000000000",
    // now para: rf para
    "ffff0c00140000000000070000000000000000000000000000000000",
    // // delay 1s
    // set workmode
    "ffffd40012000000010101001510000000000000000000000000",
    // start rf
    "ffff1200080000000001000000000000",
  )

@Composable
fun DebugMessagesMenu(
  module: Module,
  enqueue: (MessageContent) -> Unit,
  enqueueRaw: (String) -> Unit,
  updateModule: (Module) -> Unit,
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
      Icon(
        Icons.Default.MoreVert,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimary,
      )
    }
    AnimatedVisibility(expanded) {
      DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = Modifier,
      ) {
        HorizontalDivider()
        DropdownMenuItem(
          text = { Text(text = "official message") },
          onClick = {
            expanded = false
            officialMessages.forEach {
              enqueueRaw(it)
            }
          },
          leadingIcon = {
            Text(
              text = "0x??",
              modifier =
                Modifier
                  .background(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shape = RectangleShape,
                  ).padding(2.dp),
              color = MaterialTheme.colorScheme.inverseOnSurface,
              style = MaterialTheme.typography.bodySmall,
              fontFamily = FontFamily.Monospace,
            )
          },
        )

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
            expanded = false
          }
        }

        HorizontalDivider()

        listOf(
          MessageAlpha(RecvPktType.RecvQueryVer, MessageRecvQueryVer()),
        ).forEach {
          MessageMenuItem(it) { mc ->
            enqueue(mc)
            expanded = false
          }
        }

        listOf(
          MessageAlpha(RecvPktType.RecvRebootEnb, MessageRecvRebootEnb()),
//          MessageAlpha(RecvPktType.RecvFactoryConfig, MessageRecvFactoryConfig()),
        ).forEach {
          MessageMenuItem(it) { mc ->
            enqueue(mc)
            updateModule(module.deactivate())
            expanded = false
          }
        }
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
          Modifier
            .background(
              color = MaterialTheme.colorScheme.inverseSurface,
              shape = RectangleShape,
            ).padding(2.dp),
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
          Modifier
            .background(
              color = MaterialTheme.colorScheme.inverseSurface,
              shape = RectangleShape,
            ).padding(2.dp),
        color = MaterialTheme.colorScheme.inverseOnSurface,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
      )
    },
  )
}
