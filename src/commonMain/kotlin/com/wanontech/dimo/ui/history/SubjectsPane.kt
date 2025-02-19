package com.wanontech.dimo.ui.history

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.subjects.SubjectActions
import com.wanontech.dimo.ui.subjects.SubjectSyncState
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.FileUpload
import compose.icons.tablericons.UserPlus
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

  SubjectEditNew(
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

//  AnimatedVisibility(showDialog) {
//    SubjectEdit(
//      subject = editingSubject,
//      onDismiss = {
//        showDialog.targetState = false
//        editingSubject = Subject.template()
//      },
//      onConfirm = {
//        showDialog.targetState = false
//        actions.saveSubject(it)
//        editingSubject = Subject.template()
//      },
//    )
//  }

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
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
      modifier =
        Modifier
          .requiredHeight(36.dp)
          .padding(horizontal = Sizes.blockPadding),
    ) {
      Text(
        text = stringResource(Res.string.title_subjects),
        style = Types.bold,
        color = Colors.active,
      )
      Spacer(modifier = Modifier.weight(1.0f))

      SlimIconButton(
        onClick = {
          editingSubject = Subject.template()
          showDialog.targetState = true
        },
        icon = TablerIcons.UserPlus,
        tooltip = "add user",
      )

      // FIXME
//      SlimIconButton(
//        onClick = {
//          actions.downloadSubjects()
//        },
//        icon = TablerIcons.CloudDownload,
//        tooltip = "download",
//      )

      SlimIconButton(
        onClick = viewModel::loadSubjects,
        icon = TablerIcons.FileUpload,
        tooltip = "load predefined",
      )
    }

    HorizontalDivider(
      thickness = 1.dp,
      color = Colors.divider,
    )

    if (subjects.isNotEmpty()) {
      LazyColumn(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1.0f)
            .padding(8.dp),
      ) {
        items(subjects) { subject ->
          SubjectSummaryItem(
            subject = subject,
            saveSubject = actions.saveSubject,
            deleteSubject = actions.deleteSubject,
            editSubject = {
              editingSubject = subject
              showDialog.targetState = true
            },
            onSelect = onItemSelect,
            modifier =
              Modifier
                .fillMaxWidth()
                .border(
                  1.dp,
                  color = if (subject.ein == currentEin) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                  shape = MaterialTheme.shapes.extraSmall,
                ).padding(2.dp),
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
