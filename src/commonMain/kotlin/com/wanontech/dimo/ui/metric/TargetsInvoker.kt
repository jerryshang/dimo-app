package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.alpha.updateAlphaTargets
import com.wanontech.dimo.module.beta.updateBetaTargets
import compose.icons.TablerIcons
import compose.icons.tablericons.Users

@Composable
fun TargetsInvoker(
  module: Module,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  targets: List<Target>,
  updateTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog by remember(modalState) {
    mutableStateOf(modalState is ModalState.Targets || modalState is ModalState.TargetsAdd)
  }

  IconButton(onClick = { updateModalState(ModalState.Targets) }, modifier = modifier) {
    Icon(
      imageVector = TablerIcons.Users,
      contentDescription = null,
      modifier = Modifier.size(24.dp),
      tint = MaterialTheme.colorScheme.onSurface,
    )
  }

  AnimatedVisibility(showDialog) {
    TargetsFormDialog(
      targets = targets,
      saveTarget = updateTarget,
      deleteTarget = deleteTarget,
      modalState = modalState,
      updateModalState = updateModalState,
      onDismiss = {
        updateModalState(ModalState.None)

        val activeTargets = targets.filter { it.active }

        when (module) {
          is Module.ModuleBeta -> {
            postEvent("beta:: Update blacklist ${activeTargets.joinToString { it.ein }}")
            updateBetaTargets(activeTargets, enqueue)
          }

          is Module.ModuleAlpha -> {
            postEvent("alpha:: Update blacklist ${activeTargets.joinToString { it.ein }}")
            updateAlphaTargets(activeTargets, module.funcPara, enqueue)
          }

          else -> {
            postEvent("Target updated to ${activeTargets.joinToString { it.ein }}")
          }
        }
      },
    )
  }
}
