package com.wanontech.dimo.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.ui.events.EventsPane
import com.wanontech.dimo.ui.home.MeasurePanel
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.metric.MetricsContainer

@Composable
actual fun MainArea(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  metrics: List<Metric>,
  capturingSummaries: List<EinSummary>,
  detections: List<Target>,
  activeSummaries: Map<String, List<AreaSummary>>,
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
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  mission: Mission,
  actions: Actions,
  modifier: Modifier,
  savedState: Any?,
) {
  val center by remember(terminalLocation) { mutableStateOf(terminalLocation) }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize(),
  ) {
    val areaHeight = with(LocalDensity.current) { constraints.maxHeight.toDp() }

    MapBoard(
      movement = movement,
      terminalLocation = center,
      activeSummaries = activeSummaries,
      focusedEin = focusedEin,
      prefs = prefs,
      modifier = Modifier.fillMaxSize(),
      savedState?.let { it as Bundle } ?: Bundle(),
    )

    EventsPane(
      modifier =
        Modifier
          .heightIn(max = (areaHeight - targetIndicatorMaxHeight))
          .padding(8.dp)
          .align(Alignment.TopStart)
          .offset(x = 0.dp, y = 0.dp)
          .requiredWidth(eventsPaneWidth)
          .background(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.shapes.extraSmall,
          ),
//          .padding(8.dp),
    )

    if (prefs.experimental.enableNewUi) {
      MeasurePanel(
        activeTargets = detections,
        captures = capturingSummaries,
        actions = actions,
        modifier =
          Modifier
            .heightIn(max = targetIndicatorMaxHeight)
            .padding(8.dp)
            .align(Alignment.BottomStart)
            .offset(x = 0.dp, y = (-0).dp)
            .requiredWidth(targetIndicatorWidth)
            .background(
              MaterialTheme.colorScheme.surfaceContainerLow,
              MaterialTheme.shapes.extraSmall,
            ),
//            .padding(8.dp),
      )
    } else {
      MetricsContainer(
        enqueue = enqueue,
        postEvent = postEvent,
        captures = capturingSummaries,
        detections = detections,
        prefs = prefs,
        module = module,
        targets = targets,
        saveTarget = saveTarget,
        deleteTarget = deleteTarget,
        deactivateTargets = deactivateTargets,
        modalState = modalState,
        updateModalState = updateModalState,
        focusedEin = focusedEin,
        updateFocusedEin = updateFocusedEin,
        mission = mission,
        actions = actions,
        modifier =
          Modifier
            .heightIn(max = targetIndicatorMaxHeight)
            .padding(8.dp)
            .align(Alignment.BottomStart)
            .offset(x = 0.dp, y = (-0).dp)
            .requiredWidth(targetIndicatorWidth)
            .background(
              MaterialTheme.colorScheme.surfaceContainerLow,
              RectangleShape,
            ).padding(8.dp),
      )
    }
  }
}
