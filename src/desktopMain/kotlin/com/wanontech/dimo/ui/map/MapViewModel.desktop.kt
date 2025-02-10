package com.wanontech.dimo.ui.map

import androidx.lifecycle.ViewModel
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

actual class MapViewModel actual constructor(
  actual val db: Database,
  actual val prefsStream: StateFlow<UserPreferences>,
  actual val missionStream: StateFlow<Mission>,
  actual val focusedEinStream: StateFlow<String>,
  actual val locationStream: StateFlow<Location>,
  actual val terminalLocationStream: MutableStateFlow<Location>,
  actual val vm: AppViewModel,
) : ViewModel()
