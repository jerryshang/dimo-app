package com.wanontech.dimo.ui.home.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.LocalSubjects
import com.wanontech.dimo.ui.subjects.SubjectItemWithToggle
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing

@Composable
fun SubjectsTab() {
  val subjects = LocalSubjects.current

  LazyColumn(
    modifier =
      LocalBorder.current then
        Modifier
          .fillMaxWidth()
          .padding(horizontal = Spacing.spacing04.dp),
  ) {
    itemsIndexed(subjects) { idx, subject ->
      SubjectItemWithToggle(subject = subject)
      if (idx < subjects.lastIndex) {
        Box(modifier = Modifier.size(Spacing.spacing03.dp))
        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Colors.borderSubtle02))
        Box(modifier = Modifier.size(Spacing.spacing03.dp))
      }
    }
  }
}
