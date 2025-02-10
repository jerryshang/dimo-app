package com.wanontech.dimo.ui.map

import androidx.lifecycle.ViewModel
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

expect class MapViewModel(
  db: Database,
  prefsStream: StateFlow<UserPreferences>,
  missionStream: StateFlow<Mission>,
  focusedEinStream: StateFlow<String>,
  locationStream: StateFlow<Location>,
  terminalLocationStream: MutableStateFlow<Location>,
  vm: AppViewModel,
) : ViewModel {
  val db: Database
  val missionStream: StateFlow<Mission>
  val focusedEinStream: StateFlow<String>
  val locationStream: StateFlow<Location>
  val prefsStream: StateFlow<UserPreferences>
  val terminalLocationStream: MutableStateFlow<Location>
  val vm: AppViewModel
}
