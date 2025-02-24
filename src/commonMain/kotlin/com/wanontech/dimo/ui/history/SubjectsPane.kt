package com.wanontech.dimo.ui.history

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
// import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_no_data
import com.wanontech.dimo.resources.title_subjects
import com.wanontech.dimo.ui.subjects.SubjectActions
import com.wanontech.dimo.ui.subjects.SubjectSyncState
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import com.wanontech.helper.dummyEin
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectsPane(
  viewModel: SubjectViewModel,
  actions: SubjectActions,
  onItemSelect: (String) -> Unit,
  currentEin: String,
  modifier: Modifier = Modifier,
) {
  val subjects by viewModel.subjects.collectAsState(listOf())

  var editingSubject by remember { mutableStateOf(Subject.template()) }
  val showDialog = remember { MutableTransitionState(false) }

  SubjectEdit(
    isOpen = showDialog.targetState,
    subject = editingSubject,
    onDismiss = {
      showDialog.targetState = false
      editingSubject = Subject.template()
    },
    onConfirm = {
      showDialog.targetState = false
      actions.saveSubject(it)
      editingSubject = Subject.template()
    },
  )

  val syncState by viewModel.syncState.collectAsState()
  if (syncState != SubjectSyncState.Idle) {
    Box(
      modifier = Modifier.fillMaxSize(),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.align(Alignment.Center),
      )
      Text(
        text = "Please wait...",
        modifier =
          Modifier
            .align(Alignment.Center)
            .padding(top = 60.dp),
        color = Color.White,
      )
    }
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Top,
  ) {
    Row(
      horizontalArrangement = Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.background(Colors.layer02),
    ) {
      Spacer(Modifier.size(Spacing.spacing04.dp))
      Text(
        text = stringResource(Res.string.title_subjects),
        style = Typography.headingCompact01,
      )
      Spacer(modifier = Modifier.weight(1.0f))

      MonoIconButton(
        onClick = {
          editingSubject = Subject.template()
          showDialog.targetState = true
        },
        icon = "add",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )

      // FIXME
//      SlimIconButton(
//        onClick = {
//          actions.downloadSubjects()
//        },
//        icon = TablerIcons.CloudDownload,
//        tooltip = "download",
//      )

      MonoIconButton(
        onClick = viewModel::loadSubjects,
        icon = "change-catalog",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
    }

    Spacer(modifier = Modifier.height(1.dp).background(Colors.borderSubtle01))

    if (subjects.isNotEmpty()) {
      LazyColumn(modifier = Modifier.fillMaxSize().padding(vertical = Spacing.spacing03.dp)) {
        items(subjects) { subject ->
          SubjectSummaryItem(
            subject = subject,
            saveSubject = actions.saveSubject,
            deleteSubject = actions.deleteSubject,
            editSubject = {
              editingSubject = subject
              showDialog.targetState = true
            },
            selected = subject.ein == currentEin,
            onClick = {
              if (currentEin == subject.ein) {
                onItemSelect(dummyEin)
              } else {
                onItemSelect(
                  subject.ein,
                )
              }
            },
            modifier =
              Modifier
                .fillMaxWidth()
                .height(ControlSize.Small.dp)
                .border(
                  1.dp,
                  color = if (subject.ein == currentEin) Colors.borderInteractive else Color.Transparent,
                ),
          )
        }
      }
    } else {
      Text(
        text = stringResource(Res.string.prompt_no_data),
        color = MaterialTheme.colorScheme.outlineVariant,
      )
    }
  }
}
