package com.wanontech.dimo.ui.home.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.LocalSubjects
import com.wanontech.dimo.ui.subjects.SubjectItemWithToggle
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing

@Composable
fun SubjectsTab() {
  val subjects = LocalSubjects.current

  LazyColumn(
    modifier =
      MehTheme.outline then
        Modifier
          .fillMaxWidth()
          .padding(horizontal = Spacing.spacing04),
  ) {
    itemsIndexed(subjects) { idx, subject ->
      SubjectItemWithToggle(subject = subject)
      if (idx < subjects.lastIndex) {
        Spacer(
          Modifier
            .padding(vertical = Spacing.spacing03)
            .height(1.dp)
            .background(MehTheme.colors.borderSubtle02),
        )
      }
    }
  }
}
