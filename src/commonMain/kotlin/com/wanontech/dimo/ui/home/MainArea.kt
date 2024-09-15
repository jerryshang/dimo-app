package com.wanontech.dimo.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.wanontech.dimo.ui.map.MapViewModel

@Composable
expect fun MainArea(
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
  modifier: Modifier = Modifier,
  savedState: Any? = null,
  mapViewModel: MapViewModel,
)
