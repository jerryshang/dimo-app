package com.wanontech.dimo.ui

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
  val prefs by vm.prefsStream.collectAsState()
  val modalState by vm.modalStateStream.collectAsState()
  val metrics by vm.metricsStream.collectAsState(listOf())

  val barBackgroundColor = Color(0xEEFFFFFF)
  MaterialTheme {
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

      MainArea(
        metrics = metrics,
        clear = vm::clearMetric,
        updateModalState = vm::updateModalState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        savedState,
      )

      BottomBar(
        moduleStream = vm.moduleStream,
        einStream = vm.einStream,
        eventsStream = vm.eventsStream,
        updateEin = vm::updateEin,
        modalState = modalState,
        updateModalState = vm::updateModalState,
        enqueue = vm::enqueueOutStream,
        postEvent = vm::postString,
        modifier =
          Modifier.requiredHeight(48.dp)
            .background(barBackgroundColor, shape = RectangleShape)
            .padding(horizontal = 8.dp),
      )
    }
  }
}
