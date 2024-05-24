package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_AUTO_MISSION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_AUTO_VACUUM
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_ENCRYPTION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_LATITUDE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_LONGITUDE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MODULE_AUTO_TARGETING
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
      prefs.mock.run {
        preferences[PREFS_MOCK_ENABLED] = enabled
        preferences[PREFS_MOCK_LONGITUDE] = longitude
        preferences[PREFS_MOCK_LATITUDE] = latitude
      }
      prefs.module.run {
        preferences[PREFS_MODULE_AUTO_TARGETING] = autoTargeting
      }
      prefs.data.run {
        preferences[PREFS_DATA_AUTO_MISSION] = autoMission
        preferences[PREFS_DATA_AUTO_VACUUM] = autoVacuum
        preferences[PREFS_DATA_ENCRYPTION] = encryption
      }
    }

  private fun mapUserPreferences(preferences: Preferences) =
    UserPreferences(
      mock =
        UserPreferences.Mock(
          enabled = preferences[PREFS_MOCK_ENABLED] ?: true,
          latitude = preferences[PREFS_MOCK_LATITUDE] ?: DEFAULT_LATITUDE,
          longitude = preferences[PREFS_MOCK_LONGITUDE] ?: DEFAULT_LONGITUDE,
        ),
      module =
        UserPreferences.Module(
          autoTargeting = preferences[PREFS_MODULE_AUTO_TARGETING] ?: false,
        ),
      data =
        UserPreferences.Data(
          autoMission = preferences[PREFS_DATA_AUTO_MISSION] ?: true,
          autoVacuum = preferences[PREFS_DATA_AUTO_VACUUM] ?: false,
          encryption = preferences[PREFS_DATA_ENCRYPTION] ?: false,
        ),
    )
}
