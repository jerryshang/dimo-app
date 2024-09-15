package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.wanontech.dimo.ui.Actions
import com.wanontech.dimo.ui.EventsLayoutMode
import com.wanontech.dimo.ui.FloatingDebugPanel
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.events.EventsPane
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings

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
    modifier =
      Modifier
        .background(Colors.background)
        .fillMaxSize()
        .padding(Spacings.spacing03),
  ) {
    if (layout.events == EventsLayoutMode.Floating) {
      EventsPane(
        modifier =
          Modifier
            .weight(1.0f)
            .fillMaxWidth()
            .offset(x = 0.dp, y = Sizes.topBarHeight)
            .padding(Spacings.spacing03),
      )
    }
    Spacer(modifier = Modifier.weight(1f))

    if (prefs.engineering.engineeringEnabled && prefs.engineering.floatingEnabled) {
      FloatingDebugPanel(modifier = Modifier.align(Alignment.CenterHorizontally))
    }

    MeasurePanel(
      subjectSummaries = subjectSummaries,
      captures = capturingSummaries,
      actions = actions,
      modifier =
        Modifier
          .fillMaxWidth(),
    )
  }
}
