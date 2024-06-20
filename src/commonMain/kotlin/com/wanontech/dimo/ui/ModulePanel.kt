package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.ui.alpha.ModuleAlpha
import com.wanontech.dimo.ui.beta.ModuleBeta

@Composable
fun ModulePanel(
  module: Module,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  enqueueRaw: (String) -> Unit,
  postEvent: (String) -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  updateModuleType: (ModuleType) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (module) {
      Module.ModuleDummy ->
        ModuleStandby(updateModuleType)

      is Module.ModuleBeta ->
        ModuleBeta(
          module = module,
          enqueue = enqueue,
          postEvent = postEvent,
          prefs = prefs,
          updatePrefs = updatePrefs,
          pollingState = pollingState,
          updatePollingState = updatePollingState,
        )

      is Module.ModuleAlpha ->
        ModuleAlpha(
          module = module,
          updateModule = updateModule,
          enqueue = enqueue,
          enqueueRaw = enqueueRaw,
          postEvent = postEvent,
          prefs = prefs,
        )

      is Module.ModuleUnknown -> TODO()
    }
  }
}
