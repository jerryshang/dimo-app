package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.ui.Actions

@Composable
fun MetricsContainer(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  captures: List<EinSummary>,
  detections: List<Target>,
  prefs: UserPreferences,
  module: Module,
  targets: List<Target>,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  deactivateTargets: () -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  focusedEin: String,
  updateFocusedEin: (String) -> Unit,
  mission: Mission,
  actions: Actions,
  modifier: Modifier = Modifier,
) {
  var showCaptureDetails by remember { mutableStateOf(false) }
  var detecting by remember(detections, module) {
    mutableStateOf(
      module.functionMode == FunctionMode.Detect ||
        (detections.isNotEmpty()),
    )
  }

  Column(
    verticalArrangement = Arrangement.Bottom,
    modifier = modifier,
  ) {
    AnimatedVisibility(detecting) {
      DetectionsPanel(
        detections = detections,
        focusedEin = focusedEin,
        onItemClicked = updateFocusedEin,
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f, fill = true)
            .heightIn(min = 60.dp, max = 180.dp),
      )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

    CapturesPanel(
      captures = captures,
      showDetails = showCaptureDetails,
      updateShowDetails = { showCaptureDetails = it },
      updateModalState = updateModalState,
      mission = mission,
      actions = actions,
      modifier =
        Modifier
          .fillMaxWidth()
          .weight(0.8f, fill = false)
          .heightIn(min = 32.dp, max = 120.dp),
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

    MetricsActionBar(
      module = module,
      enqueue = enqueue,
      postEvent = postEvent,
      prefs = prefs,
      modalState = modalState,
      updateModalState = updateModalState,
      detecting = detecting,
      toggleDetecting = { detecting = it },
      targets = targets,
      saveTarget = saveTarget,
      deleteTarget = deleteTarget,
      deactivateTargets = deactivateTargets,
      mission = mission,
      actions = actions,
      modifier = Modifier.fillMaxWidth().requiredHeight(48.dp),
    )
  }
}
