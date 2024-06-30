package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ARFCNS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_AUTO_MISSION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_AUTO_VACUUM
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_CLOUD_API
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_CLOUD_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_CLOUD_TOKEN
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_ENCRYPTION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_DATA_LAST_MISSION_ID
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENABLE_ENGINEERING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENABLE_ESTIMATE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENABLE_MOCK
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENABLE_NEW_UI
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_MODULE_TYPE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MODULE_AUTO_TARGETING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PAYLOAD_POSITION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_THEME_MODE
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.module.beta.SysArfcn
import com.wanontech.helper.dummyUuidString
import com.wanontech.helper.log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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
      prefs.module.run {
        preferences[PREFS_MODULE_AUTO_TARGETING] = autoTargeting
        preferences[PREFS_PAYLOAD_POSITION] = payloadPosition.name
        preferences[PREFS_ARFCNS] = Json.encodeToString(arfcns)
      }
      prefs.data.run {
        preferences[PREFS_DATA_AUTO_MISSION] = autoMission
        preferences[PREFS_DATA_AUTO_VACUUM] = autoVacuum
        preferences[PREFS_DATA_ENCRYPTION] = encryption
        preferences[PREFS_DATA_CLOUD_ENABLED] = cloudEnabled
        preferences[PREFS_DATA_CLOUD_API] = cloudApi
        preferences[PREFS_DATA_CLOUD_TOKEN] = cloudToken
      }
      prefs.experimental.run {
        preferences[PREFS_ENABLE_NEW_UI] = enableNewUi
        preferences[PREFS_ENABLE_MOCK] = enableMock
        preferences[PREFS_MOCK_MODULE_TYPE] = mockModuleType.name
        preferences[PREFS_ENABLE_ESTIMATE] = enableEstimate
        preferences[PREFS_ENABLE_ENGINEERING] = enableEngineering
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
      module =
        UserPreferences.Module(
          autoTargeting = preferences[PREFS_MODULE_AUTO_TARGETING] ?: true,
          payloadPosition = PayloadPosition.of(preferences[PREFS_PAYLOAD_POSITION]),
          arfcns =
            Json
              .decodeFromString<List<SysArfcn>>(preferences[PREFS_ARFCNS] ?: "[]")
              .let { it + List(4 - it.size) { SysArfcn.None } },
        ),
      data =
        UserPreferences.Data(
          autoMission = preferences[PREFS_DATA_AUTO_MISSION] ?: true,
          lastMissionId = Uuid.fromString(preferences[PREFS_DATA_LAST_MISSION_ID] ?: dummyUuidString),
          autoVacuum = preferences[PREFS_DATA_AUTO_VACUUM] ?: false,
          encryption = preferences[PREFS_DATA_ENCRYPTION] ?: false,
          cloudEnabled = preferences[PREFS_DATA_CLOUD_ENABLED] ?: false,
          cloudApi = preferences[PREFS_DATA_CLOUD_API] ?: "",
          cloudToken = preferences[PREFS_DATA_CLOUD_TOKEN] ?: "",
        ),
      experimental =
        UserPreferences.Experimental(
          enableNewUi = preferences[PREFS_ENABLE_NEW_UI] ?: true,
          enableMock = preferences[PREFS_ENABLE_MOCK] ?: false,
          mockModuleType = ModuleType.mockOf(preferences[PREFS_MOCK_MODULE_TYPE]),
          enableEstimate = preferences[PREFS_ENABLE_ESTIMATE] ?: false,
          enableEngineering = preferences[PREFS_ENABLE_ENGINEERING] ?: false,
        ),
    )
}
