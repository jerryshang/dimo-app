package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.ui.FloatingDebugPanel
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalFocusOnEin
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.dimo.ui.LocalPolling
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateBoard
import com.wanontech.dimo.ui.LocalUpdatePolling
import com.wanontech.dimo.ui.board.ConfigModal
import com.wanontech.dimo.ui.events.EventsModal
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.prefs.PrefsDrawer
import com.wanontech.dimo.ui.prefs.PrefsModal
// import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.Spacing

@Composable
fun HomeScreen(
  vm: AppViewModel,
  mapViewModel: MapViewModel,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current

  val board by vm.boardStream.collectAsState()

  val einCount by vm.einCountsStream.collectAsState(EinCount(0, 0))
  val einSummaries by vm.einSummariesStream.collectAsState(listOf())
  val subjectSummaries by vm.subjectSummariesStream.collectAsState(listOf())

  val focusedEin by vm.focusedEinStream.collectAsState()

  // for beta only
  val pollingState by vm.pollingStateStream.collectAsState()

  CompositionLocalProvider(
    LocalBoard provides board,
    LocalUpdateBoard provides vm::updateBoard,
    LocalFocusedEin provides focusedEin,
    LocalFocusOnEin provides vm::updateFocusedEin,
    LocalPolling provides pollingState,
    LocalUpdatePolling provides vm::updatePollingState,
  ) {
    PrefsModal()
    EventsModal()
    LicenseModal()
    ConfigModal()

    Box(
      modifier = modifier,
    ) {
      MainArea(
        einCount = einCount,
        einSummaries = einSummaries,
        subjectSummaries = subjectSummaries,
        modifier = Modifier.fillMaxSize(),
        mapViewModel = mapViewModel,
      )

      Column(modifier = Modifier.fillMaxWidth()) {
        TopBar(modifier = Modifier.fillMaxWidth().requiredHeight(Sizes.topBarHeight))
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(Colors.borderSubtle00),
        )
      }

      if (prefs.engineering.engineeringEnabled && prefs.engineering.floatingEnabled) {
        FloatingDebugPanel(
          vm = vm,
          modifier =
            Modifier
              .align(Alignment.BottomStart)
              .offset(x = Spacing.spacing07.dp, y = -Spacing.spacing07.dp),
        )
      }
    }
    if (prefs.ui.layout == UserPreferences.Layout.Next) {
      PrefsDrawer()
    }
  }
}
