package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.ui.Actions
import com.wanontech.dimo.ui.LocalModule
import com.wanontech.dimo.ui.LocalSwitchScreen
import com.wanontech.dimo.ui.ScreenState
import com.wanontech.dimo.ui.components.SlimSwitcher
import com.wanontech.dimo.ui.components.SwitchAnchor
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.RotateRectangle

@Composable
fun MeasurePanel(
  subjectSummaries: List<SubjectSummary>,
  captures: List<EinSummary>,
  actions: Actions,
  modifier: Modifier = Modifier,
) {
  val module = LocalModule.current
  val switchScreen = LocalSwitchScreen.current

  var detecting by remember(subjectSummaries, module) {
    mutableStateOf(
      module.functionMode == FunctionMode.Detect ||
        subjectSummaries.isNotEmpty(),
    )
  }

  Column(
    modifier =
      modifier
        .padding(8.dp)
        .background(color = Colors.bar, shape = RoundedCornerShape(size = Sizes.cornerRadius))
        .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (detecting && subjectSummaries.isNotEmpty()) {
      LazyColumn(
        modifier = Modifier.heightIn(min = 0.dp, max = 96.dp),
      ) {
        items(subjectSummaries) {
          SubjectMetricItem(
            subjectSummary = it,
            modifier =
              Modifier
                .requiredHeight(48.dp)
                .fillMaxWidth()
                .padding(vertical = 2.dp)
                .background(
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  shape = MaterialTheme.shapes.extraSmall,
                ),
          )
        }
      }
    }

    Row(
      modifier = Modifier.requiredHeight(32.dp).padding(vertical = 2.dp).padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      SlimSwitcher(
        anchor = if (detecting) SwitchAnchor.End else SwitchAnchor.Start,
        updateAnchor = {
          detecting = it.detecting()
          if (it.detecting()) {
            switchScreen(ScreenState.History(currentOnly = true, popup = true))
          } else {
            actions.deactivateSubjects()
            actions.deliverSubjects(listOf())
          }
        },
        enabled = module.active,
        modifier = Modifier.requiredWidth(64.dp),
      )

      Spacer(Modifier.weight(1f))

      CapturesCounter(
        captures = captures,
        modifier = Modifier.requiredWidth(96.dp),
      )

      Icon(
        imageVector = TablerIcons.RotateRectangle,
        contentDescription = null,
        modifier =
          Modifier
            .requiredSize(48.dp, 24.dp)
            .clickable { actions.newMission() }
            .padding(horizontal = 12.dp),
        tint = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
