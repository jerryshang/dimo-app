package com.wanontech.dimo.ui.history

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_abort
import com.wanontech.dimo.resources.action_delete
import com.wanontech.dimo.resources.prompt_delete_subject
import com.wanontech.dimo.resources.title_delete_subject
import compose.icons.TablerIcons
import compose.icons.tablericons.User
import compose.icons.tablericons.UserCheck
import dev.tireless.meh.ConfirmationModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.ControlSize
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectSummaryItem(
  subject: Subject,
  saveSubject: (Subject) -> Unit,
  deleteSubject: (Subject) -> Unit,
  editSubject: () -> Unit,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showConfirm = remember { MutableTransitionState(false) }
//  AnimatedVisibility(showConfirm) {
//    DeleteConfirm(
//      onDismiss = { showConfirm.targetState = false },
//      onConfirm = { deleteSubject(subject) },
//    )
//  }

  ConfirmationModal(
    visible = showConfirm.targetState,
    title = stringResource(Res.string.title_delete_subject),
    content = stringResource(Res.string.prompt_delete_subject),
    onDismiss = { showConfirm.targetState = false },
    onConfirm = { deleteSubject(subject) },
    danger = true,
  )

  Row(
    modifier = modifier.clickable { onSelect(subject.ein) },
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (subject.active) TablerIcons.UserCheck else TablerIcons.User,
//      tint = if (subject.active) colorDetectMode else MaterialTheme.colorScheme.onSurface,
      contentDescription = null,
      modifier =
        Modifier
          .requiredSize(32.dp)
          .clickable {
            saveSubject(subject.copy(active = !subject.active))
          },
    )
    Column(modifier = Modifier) {
      Text(
        text = subject.note ?: "",
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.SansSerif,
//        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(4.dp),
      )
    }
    Spacer(Modifier.weight(1f))
    Row {
//      Icon(
//        imageVector = TablerIcons.Edit,
//        contentDescription = null,
// //        tint = MaterialTheme.colorScheme.onSurface,
//        modifier =
//          Modifier.requiredSize(24.dp).clickable {
//            editSubject()
//          },
//      )
      MonoIconButton(
        onClick = editSubject,
        icon = "edit",
        size = ControlSize.Small,
        gap = GapSize.Unspecified,
        color = Color.Black,
      )

      MonoIconButton(
        onClick = { showConfirm.targetState = true },
        icon = "trash-can",
        size = ControlSize.Small,
        gap = GapSize.Unspecified,
        color = Color.Black,
      )
//      Icon(
//        imageVector = TablerIcons.Trash,
// //        tint = MaterialTheme.colorScheme.onSurface,
//        contentDescription = null,
//        modifier =
//          Modifier
//            .requiredSize(24.dp)
//            .clickable {
//              showConfirm.targetState = true
//            },
//      )
    }
  }
}

@Composable
fun DeleteConfirm(
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  modifier: Modifier = Modifier,
) {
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
          text = stringResource(Res.string.title_delete_subject),
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.padding(bottom = 8.dp),
        )
        Text(
          text = stringResource(Res.string.prompt_delete_subject),
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.padding(bottom = 16.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(Res.string.action_abort))
          }
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(onClick = {
            onConfirm()
            onDismiss()
          }) {
            Text(text = stringResource(Res.string.action_delete))
          }
        }
      }
    }
  }
}
