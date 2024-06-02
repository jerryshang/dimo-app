package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.MAX_ACTIVE_TARGETS
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.title_dialog_targets
import compose.icons.TablerIcons
import compose.icons.tablericons.ClipboardList
import compose.icons.tablericons.CloudDownload
import compose.icons.tablericons.UserPlus
import compose.icons.tablericons.X
import org.jetbrains.compose.resources.stringResource

@Composable
fun TargetsFormDialog(
  targets: List<Target>,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val einToAdd by remember(modalState) {
    mutableStateOf(if (modalState is ModalState.TargetsAdd) modalState.ein else null)
  }

  val newTargets = remember { mutableStateListOf<Target>() }
//  log("TargetsFormDialog.recomposition", "newTargets: $newTargets")

  val maxExceeded = remember(targets) { targets.count { it.active } >= MAX_ACTIVE_TARGETS }

  Dialog(
    onDismissRequest = {
      newTargets.clear()
      onDismiss()
    },
    properties =
      DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = false,
      ),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainer,
      shape = MaterialTheme.shapes.small,
      modifier = modifier.width(640.dp).heightIn(min = 240.dp, max = 400.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .requiredHeight(48.dp)
              .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(Res.string.title_dialog_targets),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(onClick = onDismiss, modifier = Modifier.requiredSize(32.dp)) {
            Icon(imageVector = TablerIcons.X, contentDescription = null)
          }
        }

        Column(
          modifier =
            Modifier.weight(1.0f)
              .verticalScroll(rememberScrollState()),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Top,
        ) {
          targets.forEach {
            TargetEdit(
              target = it,
              saveTarget = saveTarget,
              deleteTarget = deleteTarget,
              maxExceeded = maxExceeded,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          einToAdd?.let { ein ->
            if (targets.none { it.ein == ein }) {
              TargetEdit(
                target = Target.template().copy(ein = ein),
                saveTarget = saveTarget,
                deleteTarget = deleteTarget,
                maxExceeded = maxExceeded,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
          newTargets.forEach {
            TargetEdit(
              target = it,
              saveTarget = { toCreate ->
                saveTarget(toCreate)
                newTargets.remove(it)
              },
              deleteTarget = { toCreate ->
                newTargets.remove(toCreate)
              },
              maxExceeded = maxExceeded,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Start,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = {
              newTargets.add(Target.template())
            },
          ) {
            Icon(
              imageVector = TablerIcons.UserPlus,
              modifier = Modifier.requiredSize(20.dp),
              contentDescription = null,
            )
            Text(
              text = "New",
              modifier = Modifier.padding(horizontal = 4.dp),
              style = MaterialTheme.typography.labelLarge,
            )
          }
          if (false) {
            // hide unimplemented buttons for now
            IconButton(
              onClick = {},
              modifier = Modifier.requiredSize(32.dp),
              enabled = false,
            ) {
              Icon(imageVector = TablerIcons.CloudDownload, contentDescription = null)
            }
            IconButton(
              onClick = {},
              modifier = Modifier.requiredSize(32.dp),
              enabled = false,
            ) {
              Icon(imageVector = TablerIcons.ClipboardList, contentDescription = null)
            }
          }
          Spacer(Modifier.weight(1.0f))
        }
      }
    }
  }
}
