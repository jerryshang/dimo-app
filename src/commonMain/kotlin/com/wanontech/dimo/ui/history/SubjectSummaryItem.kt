package com.wanontech.dimo.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_delete_subject
import com.wanontech.dimo.resources.title_delete_subject
import dev.tireless.meh.ConfirmationModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.ToggleSize
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectSummaryItem(
  subject: Subject,
  saveSubject: (Subject) -> Unit,
  deleteSubject: (Subject) -> Unit,
  editSubject: () -> Unit,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val showConfirm = remember { MutableTransitionState(false) }

  ConfirmationModal(
    visible = showConfirm.targetState,
    title = stringResource(Res.string.title_delete_subject),
    content = stringResource(Res.string.prompt_delete_subject),
    onDismiss = { showConfirm.targetState = false },
    onConfirm = { deleteSubject(subject) },
    danger = true,
  )

  Row(
    modifier = modifier.clickable { onClick() },
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Spacer(Modifier.width(Spacing.spacing04))
    Toggle(
      checked = subject.active,
      onCheckedChange = {
        saveSubject(subject.copy(active = !subject.active))
      },
      size = ToggleSize.Small,
    )

    Column(modifier = Modifier) {
      Text(
        text = subject.ein,
        style = Typography.label02,
        color = MehTheme.colors.textPrimary,
      )
      Spacer(Modifier.size(Spacing.spacing02))
      Text(
        text = subject.note ?: "",
        style = Typography.body01,
        color = MehTheme.colors.textSecondary,
        modifier = Modifier.padding(4.dp),
      )
    }
    Spacer(Modifier.weight(1f))

    AnimatedVisibility(selected) {
      Row {
        MonoIconButton(
          onClick = editSubject,
          icon = "edit",
          iconSize = IconSize.Small,
          size = ControlSize.Medium,
          gap = GapSize.Compact,
        )

        MonoIconButton(
          onClick = { showConfirm.targetState = true },
          icon = "trash-can",
          iconSize = IconSize.Small,
          size = ControlSize.Medium,
          gap = GapSize.Compact,
        )
      }
    }
  }
}
