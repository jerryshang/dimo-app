package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.home.widget.BoardActions
import com.wanontech.dimo.ui.home.widget.MissionActions
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings

@Composable
fun MainArea(
  einCount: EinCount,
  einSummaries: List<EinSummary>,
  subjectSummaries: List<SubjectSummary>,
  mapViewModel: MapViewModel,
  modifier: Modifier,
) {
  BoxWithConstraints(modifier = modifier) {
    MapBoard(
      vm = mapViewModel,
      modifier = Modifier.fillMaxSize(),
    )

    MeasurePanel(
      einCount = einCount,
      einSummaries = einSummaries,
      subjectSummaries = subjectSummaries,
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .offset(y = -Spacings.spacing06)
          .requiredHeight(Sizes.bottomBarHeight),
    )

    MissionActions(
      subjectSummaries = subjectSummaries,
      modifier =
        Modifier
          .align(Alignment.BottomStart)
          .offset(x = Spacings.spacing04, y = -Spacings.spacing06),
    )

    BoardActions(
      modifier =
        Modifier
          .align(Alignment.TopEnd)
          .offset(x = -Spacings.spacing04, y = Sizes.topBarHeight + Spacings.spacing04),
    )
  }
}
