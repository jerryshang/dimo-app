package com.wanontech.dimo

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.benasher44.uuid.Uuid
import com.wanontech.helper.dummyUuid

data class UserPreferences(
  val dummy: Boolean = false,
  val mock: Mock = Mock(),
  val module: Module = Module(),
  val data: Data = Data(),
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

  data class Data(
    val autoMission: Boolean = true,
    val lastMissionId: Uuid = dummyUuid,
    val autoVacuum: Boolean = false,
    val encryption: Boolean = true,
  )

  data class General(
    val themeMode: ThemeMode = ThemeMode.Auto,
  )

  data class Experimental(
    val enableMock: Boolean = false,
    val enableEstimateMode: Boolean = false,
  )

  companion object {
    val None = UserPreferences(dummy = true)
  }

  object Keys {
    val PREFS_MOCK_ENABLED = booleanPreferencesKey("mock_enabled")
    val PREFS_MOCK_LATITUDE = floatPreferencesKey("mock_latitude")
    val PREFS_MOCK_LONGITUDE = floatPreferencesKey("mock_longitude")
    val PREFS_MODULE_AUTO_TARGETING = booleanPreferencesKey("module_auto_targeting")
    val PREFS_DATA_AUTO_MISSION = booleanPreferencesKey("data_auto_mission")
    val PREFS_DATA_LAST_MISSION_ID = stringPreferencesKey("data_last_mission_id")
    val PREFS_DATA_AUTO_VACUUM = booleanPreferencesKey("data_auto_vacuum")
    val PREFS_DATA_ENCRYPTION = booleanPreferencesKey("data_encryption")
  }
}
