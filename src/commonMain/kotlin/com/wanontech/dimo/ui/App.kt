package com.wanontech.dimo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.AppViewModel

@Composable
fun App(
  vm: AppViewModel,
  savedState: Any? = null,
) {
  var debug by remember { mutableStateOf(false) }

  val barBackgroundColor = Color(0xEEFFFFFF)
  MaterialTheme {
    val modal = vm.modalStateStream.collectAsState()
    val metrics by vm.metricsStream.collectAsState(listOf())
    Column(
      Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TopBar(
        deviceStream = vm.deviceStream,
        moduleStream = vm.moduleStream,
        updateModule = vm::updateModule,
        enqueue = vm::enqueueOutStream,
        postEvent = vm::postString,
        debug = debug,
        toggleDebug = { debug = it },
        modifier =
          Modifier.requiredHeight(48.dp)
            .background(barBackgroundColor, shape = RectangleShape)
            .padding(horizontal = 8.dp),
      )

      MainArea(metrics, vm::clearMetric, modifier = Modifier.weight(1f).fillMaxWidth(), savedState)

      BottomBar(
        moduleStream = vm.moduleStream,
        einStream = vm.einStream,
        eventsStream = vm.eventsStream,
        updateEin = vm::updateEin,
        enqueue = vm::enqueueOutStream,
        modifier =
          Modifier.requiredHeight(48.dp)
            .background(barBackgroundColor, shape = RectangleShape)
            .padding(horizontal = 8.dp),
      )
    }
    val prefs by vm.prefsStream.collectAsState()
    var shouldNotice by remember { mutableStateOf(prefs.ready() && prefs.mock.enabled) }

    AnimatedVisibility(shouldNotice) {
      SettingsDialog(
        hideDialog = {
          shouldNotice = false
          vm.updateMockPrefs(prefs.mock.copy(enabled = false))
        },
      )
    }
  }
}
