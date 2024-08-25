package com.wanontech.dimo.ui.home

import androidx.lifecycle.ViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import kotlinx.coroutines.flow.StateFlow

expect class MapViewModel(
  db: Database,
  prefsStream: StateFlow<UserPreferences>,
  missionStream: StateFlow<Mission>,
  focusedEinStream: StateFlow<String>,
  locationStream: StateFlow<Location>,
) : ViewModel {
  val db: Database
  val missionStream: StateFlow<Mission>
  val focusedEinStream: StateFlow<String>
  val locationStream: StateFlow<Location>
  val prefsStream: StateFlow<UserPreferences>
}
