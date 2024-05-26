package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.module.alpha.ap.MessageRecvWorkModeConfig
import compose.icons.TablerIcons
import compose.icons.tablericons.ChevronDown
import compose.icons.tablericons.ChevronRight

@Composable
fun SyncModeSwitcher(
  workModeConfig: MessageRecvWorkModeConfig,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDropdown by remember { mutableStateOf(false) }

  var current by remember(workModeConfig) { mutableStateOf(workModeConfig.syncMode) }

  Box(
    modifier = modifier.wrapContentSize(Alignment.TopStart),
  ) {
    AssistChip(
      onClick = { showDropdown = true },
      label = {
        Text(
          text = current.note,
          color = MaterialTheme.colorScheme.onPrimary,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = if (showDropdown) TablerIcons.ChevronDown else TablerIcons.ChevronRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
        )
      },
    )
    AnimatedVisibility(showDropdown) {
      DropdownMenu(
        expanded = showDropdown,
        onDismissRequest = { showDropdown = false },
      ) {
        SyncMode.selectable.forEach {
          DropdownMenuItem(
            text = { Text(text = it.note) },
            onClick = {
              current = it
              enqueue(
                MessageAlpha(
                  RecvPktType.RecvWorkModeConfig,
                  workModeConfig.copy(syncMode = it),
                ),
              )
              showDropdown = false
            },
          )
        }
      }
    }
  }
}
