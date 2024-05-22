package com.wanontech.dimo

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey

data class UserPreferences(
  val mock: Mock = Mock(),
  val module: Module = Module(),
) {
  data class Mock(
    val enabled: Boolean = false,
    val latitude: Float = DEFAULT_LATITUDE,
    val longitude: Float = DEFAULT_LONGITUDE,
  )

  data class Module(
//    val defaultFunctionMode: FunctionMode = FunctionMode.Detect,
    val autoTargeting: Boolean = true,
  )

  companion object {
    val None = UserPreferences()
  }

  object Keys {
    val PREFS_MOCK_ENABLED = booleanPreferencesKey("mock_enabled")
    val PREFS_MOCK_LATITUDE = floatPreferencesKey("mock_latitude")
    val PREFS_MOCK_LONGITUDE = floatPreferencesKey("mock_longitude")
    val PREFS_MODULE_AUTO_TARGETING = booleanPreferencesKey("module_auto_targeting")
  }
}
