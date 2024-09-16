package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.Actions
import com.wanontech.dimo.ui.FloatingDebugPanel
import com.wanontech.dimo.ui.map.MapBoard
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings

@Composable
fun MainArea(
  capturingSummaries: List<EinSummary>,
  subjectSummaries: List<SubjectSummary>,
  prefs: UserPreferences,
  terminalLocation: Location,
  actions: Actions,
  modifier: Modifier,
  mapViewModel: MapViewModel,
) {
  val center by remember(terminalLocation) { mutableStateOf(terminalLocation) }

  BoxWithConstraints(modifier = modifier) {
    val areaWidth = with(LocalDensity.current) { constraints.maxWidth.toDp() }

    MapBoard(
      vm = mapViewModel,
      terminalLocation = center,
      modifier = Modifier.fillMaxSize(),
    )

    MeasurePanel(
      subjectSummaries = subjectSummaries,
      captures = capturingSummaries,
      actions = actions,
      modifier =
        Modifier
          .heightIn(max = Sizes.subjectIndicatorMaxHeight)
          .align(Alignment.BottomCenter)
          .requiredWidth(areaWidth.div(2))
          .padding(8.dp),
    )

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
