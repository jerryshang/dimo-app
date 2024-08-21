package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.ui.events.EventsPane
import com.wanontech.dimo.ui.home.MapViewModel
import com.wanontech.dimo.ui.home.MeasurePanel

@Composable
actual fun MainArea(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  capturingSummaries: List<EinSummary>,
  detections: List<Subject>,
  activeSummaries: Map<String, List<AreaSummary>>,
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
  BoxWithConstraints(
    modifier = Modifier.fillMaxSize(),
  ) {
    val areaHeight = with(LocalDensity.current) { constraints.maxHeight.toDp() }

    EventsPane(
      modifier =
        Modifier
          .requiredHeight(areaHeight - subjectIndicatorMaxHeight)
          .padding(8.dp)
          .align(Alignment.TopStart)
          .offset(x = 0.dp, y = 0.dp)
          .fillMaxWidth()
          .background(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.shapes.extraSmall,
          ).padding(8.dp),
    )

    MeasurePanel(
      activeSubjects = detections,
      captures = capturingSummaries,
      actions = actions,
      modifier =
        Modifier
          .padding(8.dp)
          .align(Alignment.BottomStart)
          .offset(x = 0.dp, y = (-0).dp)
          .fillMaxWidth()
          .background(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.shapes.extraSmall,
          ),
    )
  }
}
