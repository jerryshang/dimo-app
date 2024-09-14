package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.wanontech.dimo.ui.theme.spacing03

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
  val layout = LocalUiState.current
  Column(
    modifier = Modifier.background(Color.White).fillMaxSize().padding(spacing03),
  ) {
    if (layout.events == EventsLayoutMode.Floating) {
      EventsPane(
        modifier =
          Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .background(
              MaterialTheme.colorScheme.surfaceContainerLow,
              MaterialTheme.shapes.extraSmall,
            ),
      )
    }
    Spacer(modifier = Modifier.weight(1f))

    if (prefs.engineering.engineeringEnabled && prefs.engineering.floatingEnabled) {
      FloatingDebugPanel(modifier = Modifier.fillMaxWidth())
    }

    MeasurePanel(
      subjectSummaries = subjectSummaries,
      captures = capturingSummaries,
      actions = actions,
      modifier =
        Modifier
          .fillMaxWidth()
          .background(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.shapes.extraSmall,
          ),
    )
  }
}
