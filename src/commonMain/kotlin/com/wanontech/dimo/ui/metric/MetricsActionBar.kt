package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.ui.MissionActions

@Composable
fun MetricsActionBar(
  module: Module,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  prefs: UserPreferences,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  detecting: Boolean,
  toggleDetecting: (Boolean) -> Unit,
  targets: List<Target>,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  deactivateTargets: () -> Unit,
  mission: Mission,
  missionActions: MissionActions,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    FunctionModeSwitch(
      module = module,
      enqueue = enqueue,
      postEvent = postEvent,
      prefs = prefs,
      detecting = detecting,
      toggleDetecting = toggleDetecting,
      updateModalState = updateModalState,
      deactivateTargets = deactivateTargets,
    )

    Spacer(modifier = Modifier.weight(1.0f))

    TargetsInvoker(
      module = module,
      enqueue = enqueue,
      postEvent = postEvent,
      targets = targets,
      updateTarget = saveTarget,
      deleteTarget = deleteTarget,
      modalState = modalState,
      updateModalState = updateModalState,
    )
  }
}
