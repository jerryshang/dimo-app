package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.GpsSyncState
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.module.alpha.stringRes
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_sync_freerun
import com.wanontech.dimo.resources.label_sync_gps
import com.wanontech.dimo.resources.prompt_gps_sync_failed
import com.wanontech.dimo.resources.title_gps_sync_failed
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.AlertTriangle
import compose.icons.tablericons.CircleCheck
import compose.icons.tablericons.CircleDashed
import compose.icons.tablericons.CircleOff
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Run
import compose.icons.tablericons.Satellite
import org.jetbrains.compose.resources.stringResource

@Composable
fun SyncModeSwitcher(
  module: Module.ModuleAlpha,
  updateModule: (Module.ModuleAlpha) -> Unit,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDropdown by remember { mutableStateOf(false) }

  var currentSyncMode by remember(module.workMode) {
    mutableStateOf(
      module.workMode?.syncMode ?: SyncMode.Unknown,
    )
  }

  val showDialog =
    remember(module) {
      MutableTransitionState(
        module.workMode?.syncMode == SyncMode.Gps &&
          module.gpsSyncState == GpsSyncState.Failed,
      )
    }

  AnimatedVisibility(showDialog) {
    Dialog(
      onDismissRequest = { showDialog.targetState = false },
      properties =
        DialogProperties(
          dismissOnBackPress = false,
          dismissOnClickOutside = false,
          usePlatformDefaultWidth = true,
        ),
    ) {
      Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier,
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .requiredHeight(48.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = TablerIcons.AlertTriangle,
              contentDescription = null,
              modifier = Modifier.requiredSize(32.dp),
            )
            Spacer(Modifier.requiredWidth(4.dp))
            Text(
              text = stringResource(Res.string.title_gps_sync_failed),
              style = MaterialTheme.typography.titleLarge,
            )
          }

          Text(
            text = stringResource(Res.string.prompt_gps_sync_failed),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
          )

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .requiredHeight(60.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Spacer(modifier = Modifier.weight(1.0f))
            TextButton(
              onClick = {
                updateModule(module.copy(gpsSyncState = GpsSyncState.Unknown))
                module.workMode?.let {
                  enqueue(
                    MessageAlpha(
                      RecvPktType.RecvWorkModeConfig,
                      it.copy(syncMode = SyncMode.Free),
                    ),
                  )
                }
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(text = stringResource(Res.string.label_sync_freerun))
            }
            TextButton(
              onClick = {
                updateModule(module.copy(gpsSyncState = GpsSyncState.Unknown))
                module.workMode?.let {
                  enqueue(
                    MessageAlpha(
                      RecvPktType.RecvWorkModeConfig,
                      it.copy(syncMode = SyncMode.Gps),
                    ),
                  )
                }
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(text = stringResource(Res.string.label_sync_gps))
            }
          }
        }
      }
    }
  }
  Box(
    modifier = modifier.wrapContentSize(Alignment.TopEnd),
  ) {
    IconButton(
      onClick = { showDropdown = true },
      enabled = module.active,
    ) {
      Box(modifier = Modifier.requiredSize(36.dp)) {
        Icon(
          imageVector = currentSyncMode.icon(),
          contentDescription = null,
          modifier = Modifier.requiredSize(24.dp).align(alignment = Alignment.Center),
          tint =
            if (module.active) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.outline
            },
        )
        if (module.workMode?.syncMode == SyncMode.Gps) {
          Box(
            modifier = Modifier.requiredSize(16.dp).align(Alignment.TopEnd),
          ) {
            Icon(
              imageVector = module.gpsSyncState.icon(),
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
              currentSyncMode = mode
              module.workMode?.let {
                enqueue(
                  MessageAlpha(
                    RecvPktType.RecvWorkModeConfig,
                    it.copy(syncMode = mode),
                  ),
                )
              }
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

fun GpsSyncState.icon() =
  when (this) {
    GpsSyncState.Success -> TablerIcons.CircleCheck
    GpsSyncState.Failed -> TablerIcons.CircleOff
    GpsSyncState.Unknown -> TablerIcons.CircleDashed
  }
