package com.wanontech.dimo

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey

data class UserPreferences(
  val mock: Mock = Mock(),
) {
  fun ready(): Boolean = this != NotReady

  data class Mock(
    val enabled: Boolean = false,
    val latitude: Float = DEFAULT_LATITUDE,
    val longitude: Float = DEFAULT_LONGITUDE,
  )

  companion object {
    val NotReady = UserPreferences()
  }

  object Keys {
    val PREFS_MOCK_ENABLED = booleanPreferencesKey("mock_enabled")
    val PREFS_MOCK_LATITUDE = floatPreferencesKey("mock_latitude")
    val PREFS_MOCK_LONGITUDE = floatPreferencesKey("mock_longitude")
  }
}
