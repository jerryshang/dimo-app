package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_LATITUDE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_LONGITUDE
import com.wanontech.helper.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

class UserPreferencesRepository(
  private val dataStore: DataStore<Preferences>,
) {
  val prefsStream: Flow<UserPreferences> =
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

  fun updateMockPrefs(mock: UserPreferences.Mock) =
    CoroutineScope(Dispatchers.Default).launch {
      dataStore.edit { preferences ->
        log("UserPrefsRepo", "mock prefs to save: $mock")
        preferences[PREFS_MOCK_ENABLED] = mock.enabled
        preferences[PREFS_MOCK_LONGITUDE] = mock.longitude
        preferences[PREFS_MOCK_LATITUDE] = mock.latitude
      }
    }

  private fun mapUserPreferences(preferences: Preferences) =
    UserPreferences(
      mock =
        UserPreferences.Mock(
          enabled = preferences[PREFS_MOCK_ENABLED] ?: true,
          latitude = preferences[PREFS_MOCK_LATITUDE] ?: HOME_LATITUDE,
          longitude = preferences[PREFS_MOCK_LONGITUDE] ?: HOME_LONGITUDE,
        ),
    )
}
