package com.wanontech.dimo.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.events.EventsPane
import com.wanontech.dimo.ui.home.MapViewModel
import com.wanontech.dimo.ui.home.MeasurePanel
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.theme.spacing06

@Composable
actual fun MainArea(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  capturingSummaries: List<EinSummary>,
  subjectSummaries: List<SubjectSummary>,
  prefs: UserPreferences,
  module: Module,
  subjects: List<Subject>,
  saveSubject: (Subject) -> Unit,
  deleteSubject: (Subject) -> Unit,
  deactivateSubject: () -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  terminalLocation: Location,
  mission: Mission,
  actions: Actions,
  modifier: Modifier,
  savedState: Any?,
  mapViewModel: MapViewModel,
) {
  val center by remember(terminalLocation) { mutableStateOf(terminalLocation) }
  val layout = LocalUiState.current

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize(),
  ) {
    val areaHeight = with(LocalDensity.current) { constraints.maxHeight.toDp() }

    MapBoard(
      terminalLocation = center,
      prefs = prefs,
      modifier = Modifier.fillMaxSize(),
      savedState = savedState?.let { it as Bundle } ?: Bundle(),
      vm = mapViewModel,
    )

    if (layout.events == EventsLayoutMode.Floating) {
      EventsPane(
        modifier =
          Modifier
            .heightIn(max = (areaHeight - subjectIndicatorMaxHeight))
            .padding(8.dp)
            .align(Alignment.TopStart)
            .offset(x = 0.dp, y = 0.dp)
            .requiredWidth(eventsPaneWidth)
            .background(
              MaterialTheme.colorScheme.surfaceContainerLow,
              MaterialTheme.shapes.extraSmall,
            ),
      )
    }

    MeasurePanel(
      subjectSummaries = subjectSummaries,
      captures = capturingSummaries,
      actions = actions,
      modifier =
        Modifier
          .heightIn(max = subjectIndicatorMaxHeight)
          .padding(8.dp)
          .align(Alignment.BottomStart)
          .offset(x = 0.dp, y = (-0).dp)
          .requiredWidth(subjectIndicatorWidth)
          .background(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.shapes.extraSmall,
          ),
    )

    if (prefs.engineering.engineeringEnabled && prefs.engineering.floatingEnabled) {
      Box(
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = spacing06),
      ) {
        FloatingDebugPanel()
      }
    }
  }
}
