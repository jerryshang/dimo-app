package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_AUTO_MISSION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_AUTO_VACUUM
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_ENCRYPTION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_LAST_MISSION_ID
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENABLE_ESTIMATE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENABLE_MOCK
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MODULE_AUTO_TARGETING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_THEME_MODE
import com.wanontech.helper.dummyUuidString
import com.wanontech.helper.log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepository(
  private val dataStore: DataStore<Preferences>,
) {
  val stream: Flow<UserPreferences> =
    dataStore.data
      .catch { exception ->
        if (exception is IOException) {
          log("UserPrefsRepo", "Error reading preferences. $exception")
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }.map {
        mapUserPreferences(it)
      }

  suspend fun updatePrefs(prefs: UserPreferences) =
    dataStore.edit { preferences ->
      prefs.general.run {
        preferences[PREFS_THEME_MODE] = themeMode.name
      }
//      prefs.mock.run {
//        preferences[PREFS_MOCK_ENABLED] = enabled
//        preferences[PREFS_MOCK_LONGITUDE] = longitude
//        preferences[PREFS_MOCK_LATITUDE] = latitude
//      }
      prefs.module.run {
        preferences[PREFS_MODULE_AUTO_TARGETING] = autoTargeting
      }
      prefs.data.run {
        preferences[PREFS_DATA_AUTO_MISSION] = autoMission
        preferences[PREFS_DATA_AUTO_VACUUM] = autoVacuum
        preferences[PREFS_DATA_ENCRYPTION] = encryption
      }
      prefs.experimental.run {
        preferences[PREFS_ENABLE_MOCK] = enableMock
        preferences[PREFS_ENABLE_ESTIMATE] = enableEstimate
      }
    }

  suspend fun updateLastMissionId(id: Uuid) =
    dataStore.edit { preferences ->
      preferences[PREFS_DATA_LAST_MISSION_ID] = id.toString()
    }

  private fun mapUserPreferences(preferences: Preferences) =
    UserPreferences(
      general =
        UserPreferences.General(
          themeMode = UserPreferences.ThemeMode.of(preferences[PREFS_THEME_MODE]),
        ),
//      mock =
//        UserPreferences.Mock(
//          enabled = preferences[PREFS_MOCK_ENABLED] ?: true,
//          latitude = preferences[PREFS_MOCK_LATITUDE] ?: DEFAULT_LATITUDE,
//          longitude = preferences[PREFS_MOCK_LONGITUDE] ?: DEFAULT_LONGITUDE,
//        ),
      module =
        UserPreferences.Module(
          autoTargeting = preferences[PREFS_MODULE_AUTO_TARGETING] ?: false,
        ),
      data =
        UserPreferences.Data(
          autoMission = preferences[PREFS_DATA_AUTO_MISSION] ?: true,
          lastMissionId = Uuid.fromString(preferences[PREFS_DATA_LAST_MISSION_ID] ?: dummyUuidString),
          autoVacuum = preferences[PREFS_DATA_AUTO_VACUUM] ?: false,
          encryption = preferences[PREFS_DATA_ENCRYPTION] ?: false,
        ),
      experimental =
        UserPreferences.Experimental(
          enableMock = preferences[PREFS_ENABLE_MOCK] ?: false,
          enableEstimate = preferences[PREFS_ENABLE_ESTIMATE] ?: false,
        ),
    )
}
