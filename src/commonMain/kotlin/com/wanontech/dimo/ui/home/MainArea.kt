package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.home.widget.BoardActions
import com.wanontech.dimo.ui.home.widget.MissionActions
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.theme.Sizes.bottomBarHeight
import com.wanontech.dimo.ui.theme.Sizes.topBarHeight
import com.wanontech.dimo.ui.theme.Spacings.spacing04
import com.wanontech.dimo.ui.theme.Spacings.spacing06
import dev.tireless.meh.theme.Spacing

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

    if (LocalPrefs.current.ui.layout == UserPreferences.Layout.Next) {
      MissionPanel(
        einCount = einCount,
        einSummaries = einSummaries,
        subjectSummaries = subjectSummaries,
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .offset(y = -Spacing.spacing05.dp),
//            .requiredHeight(bottomBarHeight)
      )
    } else {
      MeasurePanel(
        einCount = einCount,
        einSummaries = einSummaries,
        subjectSummaries = subjectSummaries,
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .offset(y = -spacing06)
            .requiredHeight(bottomBarHeight),
      )

      MissionActions(
        subjectSummaries = subjectSummaries,
        modifier =
          Modifier
            .align(Alignment.BottomStart)
            .offset(x = spacing04, y = -spacing06),
      )
    }

    BoardActions(
      modifier =
        Modifier
          .align(Alignment.TopEnd)
          .offset(x = -spacing04, y = topBarHeight + spacing04),
    )
  }
}
