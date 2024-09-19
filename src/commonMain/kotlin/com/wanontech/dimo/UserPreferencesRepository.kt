package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ALPHA_SSI_FDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ALPHA_SSI_SOURCE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ALPHA_SSI_TDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ARFCNS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_AUTO_TARGETING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_BETA_SSI_FDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_BETA_SSI_TDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_CLOUD_TOKEN
import com.wanontech.dimo.UserPreferences.Keys.PREFS_CLOUD_URL
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENGINEERING_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_FLOATING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_LANGUAGE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_LAYOUT
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_MOUNTABLE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MODULE_EARFCNS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_OBSCURATION_MODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PASSCODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PAYLOAD_POSITION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PROBABILITY
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SOUND
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SSI_SCALE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SUGGESTION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SYNC_CONFIG
import com.wanontech.dimo.UserPreferences.Keys.PREFS_THEME
import com.wanontech.dimo.UserPreferences.Keys.PREFS_UPLOAD_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_VACUUM_MODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_VIBRATION
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.DEF_ALPHA_SSI_FDD
import com.wanontech.dimo.module.alpha.DEF_ALPHA_SSI_TDD
import com.wanontech.dimo.module.beta.DEF_BETA_SSI_FDD
import com.wanontech.dimo.module.beta.DEF_BETA_SSI_TDD
import com.wanontech.dimo.module.beta.SysArfcn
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

  suspend fun updatePrefs(prefs: UserPreferences) =
    dataStore.edit { preferences ->
      prefs.ui.run {
        preferences[PREFS_THEME] = theme.name
        preferences[PREFS_LANGUAGE] = language.name
        preferences[PREFS_LAYOUT] = layout.name
      }
      prefs.module.run {
        preferences[PREFS_PAYLOAD_POSITION] = payloadPosition.name
        preferences[PREFS_AUTO_TARGETING] = autoTargeting
        preferences[PREFS_ARFCNS] = json.encodeToString(arfcns)
        preferences[PREFS_MODULE_EARFCNS] =
          json.encodeToString(earfcns.mapValues { (_, v) -> v.filterNot { it.band == Band.Unspecified } })
        preferences[PREFS_SSI_SCALE] = ssiScale.name
        preferences[PREFS_ALPHA_SSI_SOURCE] = alpha.ssiSource.name
        preferences[PREFS_ALPHA_SSI_TDD] = alpha.ssiTdd
        preferences[PREFS_ALPHA_SSI_FDD] = alpha.ssiFdd
        preferences[PREFS_BETA_SSI_TDD] = beta.ssiTdd
        preferences[PREFS_BETA_SSI_FDD] = beta.ssiFdd
      }
      prefs.function.run {
        preferences[PREFS_VIBRATION] = vibrationEnabled
        preferences[PREFS_SOUND] = soundEnabled
        preferences[PREFS_PROBABILITY] = probabilityEnabled
        preferences[PREFS_SUGGESTION] = suggestionEnabled
      }
      prefs.security.run {
        preferences[PREFS_VACUUM_MODE] = vacuumMode.name
        preferences[PREFS_OBSCURATION_MODE] = obscurationMode.name
        preferences[PREFS_PASSCODE] = passcode
      }
      prefs.cloud.run {
        preferences[PREFS_CLOUD_URL] = cloudUrl
        preferences[PREFS_CLOUD_TOKEN] = cloudToken
        preferences[PREFS_UPLOAD_ENABLED] = uploadEnabled
        preferences[PREFS_SYNC_CONFIG] = syncConfig
      }
      prefs.engineering.run {
        preferences[PREFS_ENGINEERING_ENABLED] = engineeringEnabled
        preferences[PREFS_MOCK_MOUNTABLE] = mockMountable.name
        preferences[PREFS_FLOATING] = floatingEnabled
      }
    }

  private fun mapUserPreferences(preferences: Preferences) =
    UserPreferences(
      ui =
        UserPreferences.Ui(
          theme = UserPreferences.Theme.of(preferences[PREFS_THEME]),
          language = UserPreferences.Language.of(preferences[PREFS_LANGUAGE]),
          layout = UserPreferences.Layout.of(preferences[PREFS_LAYOUT]),
        ),
      module =
        UserPreferences.Module(
          payloadPosition = PayloadPosition.of(preferences[PREFS_PAYLOAD_POSITION]),
          autoTargeting = preferences[PREFS_AUTO_TARGETING] ?: true,
          arfcns =
            Json
              .decodeFromString<List<SysArfcn>>(preferences[PREFS_ARFCNS] ?: "[]")
              .let { it + List(4 - it.size) { SysArfcn.None } },
          earfcns =
            Json
              .decodeFromString<Map<DuplexMode, List<SysArfcn>>>(
                preferences[PREFS_MODULE_EARFCNS] ?: "{}",
              ).let { dict ->
                dict +
                  (
                    DuplexMode.TDD to
                      (dict[DuplexMode.TDD] ?: listOf()).let {
                        it + List(4 - it.size) { SysArfcn.None }
                      }
                  ) +
                  (
                    DuplexMode.FDD to
                      (dict[DuplexMode.FDD] ?: listOf()).let {
                        it + List(4 - it.size) { SysArfcn.None }
                      }
                  )
              },
          ssiScale = UserPreferences.SsiScale.of(preferences[PREFS_SSI_SCALE]),
          alpha =
            UserPreferences.Module.Alpha(
              ssiSource = UserPreferences.SsiSource.of(preferences[PREFS_ALPHA_SSI_SOURCE]),
              ssiTdd = preferences[PREFS_ALPHA_SSI_TDD] ?: DEF_ALPHA_SSI_TDD,
              ssiFdd = preferences[PREFS_ALPHA_SSI_FDD] ?: DEF_ALPHA_SSI_FDD,
            ),
          beta =
            UserPreferences.Module.Beta(
              ssiTdd = preferences[PREFS_BETA_SSI_TDD] ?: DEF_BETA_SSI_TDD,
              ssiFdd = preferences[PREFS_BETA_SSI_FDD] ?: DEF_BETA_SSI_FDD,
            ),
        ),
      function =
        UserPreferences.Function(
          vibrationEnabled = preferences[PREFS_VIBRATION] ?: false,
          soundEnabled = preferences[PREFS_SOUND] ?: false,
          probabilityEnabled = preferences[PREFS_PROBABILITY] ?: false,
          suggestionEnabled = preferences[PREFS_SUGGESTION] ?: false,
        ),
      security =
        UserPreferences.Security(
          vacuumMode = UserPreferences.VacuumMode.of(preferences[PREFS_VACUUM_MODE]),
          obscurationMode = UserPreferences.ObscurationMode.of(preferences[PREFS_OBSCURATION_MODE]),
          passcode = preferences[PREFS_PASSCODE] ?: "",
        ),
      cloud =
        UserPreferences.Cloud(
          cloudUrl = preferences[PREFS_CLOUD_URL] ?: defaults.cloudUrl,
          cloudToken = preferences[PREFS_CLOUD_TOKEN] ?: defaults.cloudToken,
          uploadEnabled = preferences[PREFS_UPLOAD_ENABLED] ?: false,
          syncConfig = preferences[PREFS_SYNC_CONFIG] ?: defaults.syncConfig,
        ),
      engineering =
        UserPreferences.Engineering(
          engineeringEnabled = preferences[PREFS_ENGINEERING_ENABLED] ?: false,
          mockMountable = MountableType.from(preferences[PREFS_MOCK_MOUNTABLE]),
          floatingEnabled = preferences[PREFS_FLOATING] ?: false,
        ),
    )
}
