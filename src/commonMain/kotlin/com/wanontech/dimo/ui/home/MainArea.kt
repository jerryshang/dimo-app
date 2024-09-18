package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.FloatingDebugPanel
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.home.widget.BoardActionsBar
import com.wanontech.dimo.ui.home.widget.MissionActionsBar
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings

@Composable
fun MainArea(
  capturingSummaries: List<EinSummary>,
  subjectSummaries: List<SubjectSummary>,
  terminalLocation: Location,
  mapViewModel: MapViewModel,
  modifier: Modifier,
) {
  val prefs = LocalPrefs.current
  val center by remember(terminalLocation) { mutableStateOf(terminalLocation) }

  BoxWithConstraints(modifier = modifier) {
    MapBoard(
      vm = mapViewModel,
      terminalLocation = center,
      modifier = Modifier.fillMaxSize(),
    )

    MeasurePanel(
      subjectSummaries = subjectSummaries,
      captureSummaries = capturingSummaries,
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .offset(y = -Spacings.spacing06)
          .requiredHeight(Sizes.bottomBarHeight),
    )

    MissionActionsBar(
      subjectSummaries = subjectSummaries,
      modifier =
        Modifier
          .align(Alignment.BottomStart)
          .offset(x = Spacings.spacing04, y = -Spacings.spacing06),
    )

    if (false) {
      BoardActionsBar(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .offset(x = -Spacings.spacing04, y = Sizes.topBarHeight + Spacings.spacing04),
      )
    }

    if (prefs.engineering.engineeringEnabled && prefs.engineering.floatingEnabled) {
      Box(
        modifier =
          Modifier
            .align(Alignment.TopStart)
            .offset(x = Spacings.spacing04, y = Sizes.topBarHeight + Spacings.spacing04),
      ) {
        FloatingDebugPanel(modifier = Modifier)
      }
    }
  }
}
