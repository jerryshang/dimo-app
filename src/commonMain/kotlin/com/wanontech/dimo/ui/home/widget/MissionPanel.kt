package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.LocalActions
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Screen
import com.wanontech.dimo.ui.home.SubjectMetricItem
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography

val widthMissionPanel = 240.dp

@Composable
fun MissionPanel(
  einCount: EinCount,
  subjectSummaries: List<SubjectSummary>,
  modifier: Modifier = Modifier,
) {
  val board = LocalBoard.current
  val actions = LocalActions.current
  val updateUiState = LocalUpdateUiState.current

  var detecting by remember(subjectSummaries, board) {
    mutableStateOf(
//      board.functionMode == FunctionMode.Detect ||
      subjectSummaries.isNotEmpty(),
    )
  }

  Column(
    modifier =
      LocalBorder.current then
        modifier
          .width(widthMissionPanel)
          .background(Colors.backgroundOnMap)
          .padding(horizontal = Spacing.spacing03.dp),
  ) {
    if (detecting) {
      Row(
        modifier = Modifier.height(ControlSize.Large.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LazyColumn(
          modifier =
            Modifier
              .weight(1.0f)
              .heightIn(min = 0.dp, max = 96.dp),
          verticalArrangement = Arrangement.spacedBy(Sizes.rowGutter),
        ) {
          items(subjectSummaries) {
            SubjectMetricItem(
              subjectSummary = it,
              modifier =
                Modifier
//                  .padding(Sizes.blockPadding)
                  .fillMaxWidth()
                  .background(
                    color = Color.Unspecified,
                    shape = MaterialTheme.shapes.extraSmall,
                  ),
            )
          }
        }
        MapActions(modifier = LocalBorder.current then Modifier.size(Dp.Unspecified))
      }

      Box(
        modifier =
          Modifier
            .height(1.dp)
            .fillMaxWidth()
            .background(Colors.borderInverse.copy(alpha = 0.8f)),
      )
    }
    Row(
      modifier = Modifier.height(ControlSize.Medium.dp),
      verticalAlignment = Alignment.CenterVertically,
//      horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
    ) {
      MonoIconButton(
        onClick = { actions.newMission() },
        icon = "renew",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
      Box(
        modifier =
          Modifier
            .width(1.dp)
            .height(ControlSize.Medium.dp - 4.dp)
            .padding(vertical = 2.dp)
            .background(Colors.borderSubtle01.copy(alpha = 0.8f)),
      )
      CapturesIndicator(
        einCount = einCount,
        modifier = Modifier.weight(1.0f), // .requiredWidth(if (detecting) 100.dp else 160.dp),
        style = Typography.heading02,
      )
      Box(
        modifier =
          Modifier
            .width(1.dp)
            .height(ControlSize.Medium.dp - 4.dp)
            .padding(vertical = 2.dp)
            .background(Colors.borderSubtle01.copy(alpha = 0.8f)),
      )
      ToggleIconButton(
        onClick = {
          detecting = !detecting
          if (detecting) {
            updateUiState(Screen.History(currentOnly = true, popup = true))
          } else {
            actions.deactivateSubjects()
          }
        },
        size = ControlSize.Medium,
        iconSize = IconSize.Expressive,
        enabled = true,
        state = detecting,
        on = Pair(true, "scan--disabled"),
        off = Pair(false, "scan--alt"),
        gap = GapSize.Compact,
        offColor = Colors.supportInfo,
      )
    }
  }
}
