package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.wanontech.dimo.module.beta.MessageTypeLmt
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfgQuery
import com.wanontech.dimo.module.beta.lmt.MessageSelfCfgArfcnQuery
import org.jetbrains.compose.resources.stringResource

@Composable
fun DebugMenu(
  module: Module.ModuleBeta,
  enqueue: (MessageContent) -> Unit,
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
        tint = if (module.active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
      )
    }
    AnimatedVisibility(expanded) {
      DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = Modifier,
      ) {
        mapOf(
          MessageTypeLmt.LmtToEnbMeasUeCfgQuery to MessageMeasUeCfgQuery(),
          MessageTypeLmt.LmtToEnbSelfCfgArfcnQuery to MessageSelfCfgArfcnQuery(),
        ).forEach {
          MessageMenuItem(it.key) {
            enqueue(it.value)
            expanded = false
          }
        }
      }
    }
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
