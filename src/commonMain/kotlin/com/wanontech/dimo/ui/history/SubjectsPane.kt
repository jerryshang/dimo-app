package com.wanontech.dimo.ui.history

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_abort
import com.wanontech.dimo.resources.action_save
import com.wanontech.dimo.resources.label_subject_ein
import com.wanontech.dimo.resources.label_subject_note
import com.wanontech.dimo.resources.prompt_no_data
import com.wanontech.dimo.resources.title_edit_subject
import com.wanontech.dimo.resources.title_subjects
import com.wanontech.dimo.ui.LocalToaster
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.subjects.SubjectActions
import com.wanontech.dimo.ui.subjects.SubjectSyncState
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Download
import compose.icons.tablericons.UserPlus
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectsPane(
  viewModel: SubjectViewModel,
  summaries: List<SubjectSummary>,
  actions: SubjectActions,
  onItemSelect: (String) -> Unit,
  currentEin: String,
  modifier: Modifier = Modifier,
) {
  var editingSubject by remember { mutableStateOf(Subject.template()) }
  val showDialog = remember { MutableTransitionState(false) }
  AnimatedVisibility(showDialog) {
    SubjectEdit(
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
  }

  val error by viewModel.result.collectAsState()
  val toaster = LocalToaster.current
  LaunchedEffect(error) {
    error?.let { toaster.show(it) }
  }

  val syncState by viewModel.syncState.collectAsState()
  if (syncState != SubjectSyncState.Idle) {
    Box(
      modifier =
        Modifier
          .fillMaxSize(),
//          .background(Color.Black.copy(alpha = 0.5f)),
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
      modifier =
        Modifier
          .requiredHeight(36.dp)
          .padding(horizontal = 8.dp),
    ) {
      Text(
        text = stringResource(Res.string.title_subjects),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.weight(1.0f))

      IconButton(onClick = {
        editingSubject = Subject.template()
        showDialog.targetState = true
      }) {
        Icon(
          imageVector = TablerIcons.UserPlus,
          contentDescription = "add user",
          modifier = Modifier.size(24.dp),
        )
      }

      IconButton(onClick = {
        actions.downloadSubjects()
      }) {
        Icon(
          imageVector = TablerIcons.Download,
          contentDescription = "download",
          modifier = Modifier.size(24.dp),
        )
      }
    }

    Spacer(
      modifier =
        Modifier
          .requiredHeight(2.dp)
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    )

    if (summaries.isNotEmpty()) {
      LazyColumn(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1.0f)
            .padding(8.dp),
      ) {
        items(summaries) { summary ->
          SubjectSummaryItem(
            subjectSummary = summary,
            saveSubject = actions.saveSubject,
            deleteSubject = actions.deleteSubject,
            editSubject = {
              editingSubject = summary.subject
              showDialog.targetState = true
            },
            onSelect = onItemSelect,
            modifier =
              Modifier
                .fillMaxWidth()
                .border(
                  1.dp,
                  color = if (summary.subject.ein == currentEin) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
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

@Composable
fun SubjectEdit(
  subject: Subject,
  onDismiss: () -> Unit,
  onConfirm: (Subject) -> Unit,
  modifier: Modifier = Modifier,
) {
  val pattern = remember { Regex("^\\d*\$") }
  var current by remember { mutableStateOf(subject) }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = true,
      ),
  ) {
    Surface(
      modifier = modifier,
      shape = MaterialTheme.shapes.extraSmall,
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier =
          Modifier
            .padding(16.dp)
            .wrapContentWidth()
            .wrapContentHeight(),
      ) {
        Text(
          text = stringResource(Res.string.title_edit_subject),
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = stringResource(Res.string.label_subject_ein),
            modifier = Modifier.requiredWidth(64.dp),
          )
          SlimTextField(
            value = current.ein,
            onValueChange = {
              if (it.matches(pattern)) {
                current = current.copy(ein = it)
              }
            },
            modifier = Modifier.requiredWidth(240.dp),
            readOnly = current.source == Subject.Source.Cloud,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = stringResource(Res.string.label_subject_note),
            modifier = Modifier.requiredWidth(64.dp),
          )
          SlimTextField(
            value = current.note ?: "",
            onValueChange = {
              current = current.copy(note = it)
            },
            modifier = Modifier.weight(1.0f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(Res.string.action_abort))
          }
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(
            onClick = {
              onConfirm(current)
            },
            enabled = subject != current,
          ) {
            Text(text = stringResource(Res.string.action_save))
          }
        }
      }
    }
  }
}
