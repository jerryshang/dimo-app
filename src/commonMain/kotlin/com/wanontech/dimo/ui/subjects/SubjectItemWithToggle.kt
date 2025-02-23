package com.wanontech.dimo.ui.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_subject_note_null
import com.wanontech.dimo.ui.LocalActivateSubject
import com.wanontech.dimo.ui.LocalDeactivateSubject
import dev.tireless.meh.Text
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Colors.textSecondary
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.ToggleSize
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectItemWithToggle(
  subject: Subject,
  modifier: Modifier = Modifier,
) {
  val activateSubject = LocalActivateSubject.current
  val deactivateSubject = LocalDeactivateSubject.current

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Toggle(
      checked = subject.active,
      onCheckedChange = {
        if (subject.active) {
          deactivateSubject(subject.id)
        } else {
          activateSubject(subject.id)
        }
      },
      size = ToggleSize.Small,
    )
    Column(modifier = LocalBorder.current then Modifier.weight(1.0f)) {
      Text(text = subject.ein, style = Typography.label02, color = textPrimary)
      Box(modifier = Modifier.size(Spacing.spacing02.dp))
      Text(
        text =
          if (subject.note.isNullOrBlank()) {
            stringResource(Res.string.label_subject_note_null)
          } else {
            subject.note
          },
        style =
          if (subject.note.isNullOrBlank()) {
            Typography.label01.copy(fontStyle = FontStyle.Italic)
          } else {
            Typography.label01
          },
        color = textSecondary,
      )
    }
  }
}
