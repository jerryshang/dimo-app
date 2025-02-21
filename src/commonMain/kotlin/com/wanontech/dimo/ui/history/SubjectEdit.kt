package com.wanontech.dimo.ui.history

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.input_subject_ein_helper
import com.wanontech.dimo.resources.input_subject_ein_placeholder
import com.wanontech.dimo.resources.input_subject_note_helper
import com.wanontech.dimo.resources.input_subject_note_placeholder
import com.wanontech.dimo.resources.label_subject_edit
import com.wanontech.dimo.resources.label_subject_ein
import com.wanontech.dimo.resources.label_subject_note
import com.wanontech.dimo.resources.title_edit_subject
import dev.tireless.meh.FormModal
import dev.tireless.meh.Input
import dev.tireless.meh.theme.sizeModalFit
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectEdit(
  isOpen: Boolean,
  subject: Subject,
  onDismiss: () -> Unit,
  onConfirm: (Subject) -> Unit,
  modifier: Modifier = Modifier,
) {
  val pattern = remember { Regex("^\\d*\$") }
  var current by remember(subject) { mutableStateOf(subject) }

  FormModal(
    visible = isOpen,
    title = stringResource(Res.string.title_edit_subject),
    label = stringResource(Res.string.label_subject_edit),
    onDismiss = onDismiss,
    onConfirm = { onConfirm(current) },
    modifier = modifier.width(sizeModalFit),
  ) {
    Input(
      value = current.ein,
      onValueChange = {
        if (it.matches(pattern)) {
          current = current.copy(ein = it)
        }
      },
      placeholder = stringResource(Res.string.input_subject_ein_placeholder),
      readOnly = current.source == Subject.Source.Cloud,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      label = stringResource(Res.string.label_subject_ein),
      helper = stringResource(Res.string.input_subject_ein_helper),
    )

    Input(
      value = current.note ?: "",
      onValueChange = {
        current = current.copy(note = it)
      },
      placeholder = stringResource(Res.string.input_subject_note_placeholder),
      label = stringResource(Res.string.label_subject_note),
      helper = stringResource(Res.string.input_subject_note_helper),
    )
  }
}
