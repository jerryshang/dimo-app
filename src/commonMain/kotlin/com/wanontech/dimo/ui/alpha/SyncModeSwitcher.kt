package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.module.alpha.ap.MessageRecvWorkModeConfig
import com.wanontech.dimo.module.alpha.stringRes
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.ArrowsUpDown
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Run
import compose.icons.tablericons.Satellite
import org.jetbrains.compose.resources.stringResource

@Composable
fun SyncModeSwitcher(
  module: Module.ModuleAlpha,
  workModeConfig: MessageRecvWorkModeConfig,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDropdown by remember { mutableStateOf(false) }

  var current by remember(workModeConfig) { mutableStateOf(workModeConfig.syncMode) }

  Box(
    modifier = modifier.wrapContentSize(Alignment.TopEnd),
  ) {
    IconButton(
      onClick = { showDropdown = true },
      enabled = module.active,
    ) {
      Box(modifier = Modifier.requiredSize(36.dp)) {
        Icon(
          current.icon(),
          contentDescription = null,
          modifier = Modifier.requiredSize(24.dp).align(alignment = Alignment.Center),
          tint = MaterialTheme.colorScheme.onPrimary,
        )
        Box(
          modifier =
            Modifier
              .requiredSize(16.dp)
              .align(Alignment.TopEnd),
        ) {
          Icon(
            TablerIcons.ArrowsUpDown,
            contentDescription = null,
            modifier = Modifier.requiredSize(12.dp).align(alignment = Alignment.Center),
            tint = MaterialTheme.colorScheme.onPrimary,
          )
        }
      }
    }
    AnimatedVisibility(showDropdown) {
      DropdownMenu(
        expanded = showDropdown,
        onDismissRequest = { showDropdown = false },
      ) {
        SyncMode.selectable.forEach { mode ->
          DropdownMenuItem(
            text = { Text(text = stringResource(mode.stringRes())) },
            onClick = {
              current = mode
              enqueue(
                MessageAlpha(
                  RecvPktType.RecvWorkModeConfig,
                  workModeConfig.copy(syncMode = mode),
                ),
              )
              showDropdown = false
            },
            leadingIcon = {
              Icon(
                imageVector = mode.icon(),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
              )
            },
          )
        }
      }
    }
  }
}

fun SyncMode.icon() =
  when (this) {
    SyncMode.Free -> TablerIcons.Run
    SyncMode.Gps -> TablerIcons.Satellite
    SyncMode.Sniffer -> FontAwesomeIcons.Solid.BroadcastTower
//    SyncMode.WebConfig -> TablerIcons.Upload
    else -> TablerIcons.QuestionMark
  }
