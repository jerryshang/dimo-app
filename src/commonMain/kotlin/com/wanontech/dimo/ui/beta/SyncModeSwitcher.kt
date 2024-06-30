package com.wanontech.dimo.ui.beta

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
import com.wanontech.dimo.module.beta.SyncMode
import com.wanontech.dimo.module.beta.lmt.MessageRemModeCfg
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.ArrowsUpDown
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Satellite
import org.jetbrains.compose.resources.stringResource

@Composable
fun SyncModeSwitcher(
  module: Module.ModuleBeta,
  syncMode: SyncMode,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDropdown by remember { mutableStateOf(false) }

  var current = syncMode

  Box(
    modifier = modifier.wrapContentSize(Alignment.TopEnd),
  ) {
    IconButton(
      onClick = { showDropdown = true },
      enabled = module.configurable,
    ) {
      Box(modifier = Modifier.requiredSize(36.dp)) {
        Icon(
          current.icon(),
          contentDescription = null,
          modifier = Modifier.requiredSize(24.dp).align(alignment = Alignment.Center),
          tint =
            if (module.configurable) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.outline
            },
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
            tint =
              if (module.active) {
                MaterialTheme.colorScheme.onPrimaryContainer
              } else {
                MaterialTheme.colorScheme.outline
              },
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
                MessageRemModeCfg(mode),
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
    SyncMode.Gps -> TablerIcons.Satellite
    SyncMode.Air -> FontAwesomeIcons.Solid.BroadcastTower
    else -> TablerIcons.QuestionMark
  }
