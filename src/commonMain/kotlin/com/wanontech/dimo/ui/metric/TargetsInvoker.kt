package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
import com.wanontech.dimo.module.beta.MeasUeCfg
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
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

  IconButton(onClick = { updateModalState(ModalState.Targets) }) {
    Icon(
      imageVector = TablerIcons.Users,
      contentDescription = null,
      modifier = Modifier.size(24.dp),
    )
  }

  AnimatedVisibility(showDialog) {
    TargetsFormDialog(
      targets,
      saveTarget = updateTarget,
      deleteTarget = deleteTarget,
      modalState = modalState,
      updateModalState = updateModalState,
      onDismiss = {
        updateModalState(ModalState.None)
      },
    )
  }

  val activeTargets by remember(targets) { mutableStateOf(targets.filter { it.active }) }

  LaunchedEffect(activeTargets) {
    postEvent("Update blacklist ${activeTargets.joinToString { it.ein }}")
    if (activeTargets.isNotEmpty()) {
      if (module is Module.ModuleBeta) {
        postEvent("beta:: Update blacklist ${activeTargets.joinToString { it.ein }}")
        // TODO
        enqueue(MessageMeasUeCfg(MeasUeCfg(activeTargets[0].ein)))
      } else if (module is Module.ModuleAlpha) {
        module.funcPara?.let { para ->
          enqueue(
            MessageAlpha(
              RecvPktType.RecvFunctionPara,
              para.copy(
                controlRange = MessageRecvFunctionPara.ControlRange.Blacklist,
                controlMode = MessageRecvFunctionPara.ControlMode.Default,
              ),
            ),
          )
          enqueue(
            MessageAlpha(
              RecvPktType.RecvNowPara,
              MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
            ),
          )
        }
        postEvent("Update imsi to: ${activeTargets.joinToString { it.ein }}")
        enqueue(
          MessageAlpha(
            RecvPktType.RecvUpdateImsiLib,
            MessageRecvUpdateImsiLib(activeTargets.map(Target::ein)),
          ),
        )
      }
    }
  }
}
