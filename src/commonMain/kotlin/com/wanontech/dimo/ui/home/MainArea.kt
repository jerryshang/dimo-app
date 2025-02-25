package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.home.tab.FunctionTabs
import com.wanontech.dimo.ui.home.widget.BoardActions
import com.wanontech.dimo.ui.home.widget.MissionPanel
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.theme.Sizes.topBarHeight
import dev.tireless.meh.theme.Spacing

@Composable
fun MainArea(
  einCount: EinCount,
  subjectSummaries: List<SubjectSummary>,
  mapViewModel: MapViewModel,
  modifier: Modifier,
) {
  BoxWithConstraints(modifier = modifier) {
    MapBoard(
      vm = mapViewModel,
      modifier = Modifier.fillMaxSize(),
    )

    FunctionTabs(
      modifier =
        Modifier
          .align(Alignment.TopStart)
          .offset(x = Spacing.spacing03.dp, y = Spacing.spacing03.dp + topBarHeight),
    )

    MissionPanel(
      einCount = einCount,
      subjectSummaries = subjectSummaries,
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .offset(y = -Spacing.spacing03.dp),
    )

    BoardActions(
      modifier =
        Modifier
          .align(Alignment.CenterEnd)
          .offset(x = -Spacing.spacing04.dp),
    )
  }
}
