package com.wanontech.dimo.ui.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.title_subjects
import com.wanontech.dimo.ui.LocalFocusOnEin
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.dimo.ui.history.SubjectsPane
import com.wanontech.dimo.ui.shared.BackpressHandler
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography.heading02
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubjectsOverlay(
  viewModel: SubjectViewModel,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackpressHandler(onBack = onClose)

  val focusOnEin = LocalFocusOnEin.current
  val focusedEin = LocalFocusedEin.current

  val subjectActions =
    remember {
      SubjectActions(
        saveSubject = viewModel::saveSubject,
        saveAsSubject = viewModel::saveAsSubject,
        deleteSubject = viewModel::removeSubject,
        downloadSubjects = viewModel::downloadSubjects,
        uploadSubjects = viewModel::uploadSubjects,
      )
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MehTheme.colors.background.copy(alpha = 0.72f)),
  ) {
    Column(
      modifier =
        Modifier
          .align(Alignment.Center)
          .fillMaxWidth(0.82f)
          .fillMaxHeight(0.86f)
          .background(MehTheme.colors.layer01)
          .padding(Spacing.spacing04),
    ) {
      Header(onClose = onClose)

      Spacer(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(Spacing.spacing02)
            .background(MehTheme.colors.borderSubtle01),
      )

      SubjectsPane(
        viewModel = viewModel,
        actions = subjectActions,
        onItemSelect = { focusOnEin(it) },
        currentEin = focusedEin,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun Header(onClose: () -> Unit) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(Res.string.title_subjects),
        style = heading02,
        color = MehTheme.colors.textPrimary,
        modifier = Modifier.weight(1.0f),
      )

      MonoIconButton(
        onClick = onClose,
        icon = "close",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
      )
    }
    Spacer(modifier = Modifier.height(Spacing.spacing02))
  }
}
