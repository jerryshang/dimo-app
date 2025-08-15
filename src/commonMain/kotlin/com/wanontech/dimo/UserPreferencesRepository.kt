package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ALPHA_SSI_FDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ALPHA_SSI_SOURCE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ALPHA_SSI_TDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ARFCNS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ARFCN_PRESETS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_AUTO_TARGETING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_BETA_SSI_FDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_BETA_SSI_TDD
import com.wanontech.dimo.UserPreferences.Keys.PREFS_CLOUD_DATA_CREDENTIAL
import com.wanontech.dimo.UserPreferences.Keys.PREFS_CLOUD_DATA_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_CLOUD_DATA_ENDPOINT
import com.wanontech.dimo.UserPreferences.Keys.PREFS_CLOUD_DATA_SUBJECT
import com.wanontech.dimo.UserPreferences.Keys.PREFS_ENGINEERING_ENABLED
import com.wanontech.dimo.UserPreferences.Keys.PREFS_FLOATING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_FRAME_OFFSET_PRESETS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_GAMMA
import com.wanontech.dimo.UserPreferences.Keys.PREFS_GRID_TYPE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_LANGUAGE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_LAYOUT
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MAP_CENTER_MODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MAP_LAST_LAT
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MAP_LAST_LNG
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MAP_TYPE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MAP_ZOOM
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MOCK_BOARD_TYPE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_MODULE_EARFCNS
import com.wanontech.dimo.UserPreferences.Keys.PREFS_OBSCURATION_MODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PASSCODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PAYLOAD_POSITION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_PROBABILITY
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SHOW_OUTLINE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SOUND
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SSI_SCALE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_SUGGESTION
import com.wanontech.dimo.UserPreferences.Keys.PREFS_THEME
import com.wanontech.dimo.UserPreferences.Keys.PREFS_VACUUM_MODE
import com.wanontech.dimo.UserPreferences.Keys.PREFS_VERBOSE_LOGGING
import com.wanontech.dimo.UserPreferences.Keys.PREFS_VIBRATION
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.DuplexMode
import com.wanontech.dimo.board.alpha.DEF_ALPHA_SSI_FDD
import com.wanontech.dimo.board.alpha.DEF_ALPHA_SSI_TDD
import com.wanontech.dimo.board.beta.DEF_BETA_SSI_FDD
import com.wanontech.dimo.board.beta.DEF_BETA_SSI_TDD
import com.wanontech.dimo.board.beta.SysArfcn
import com.wanontech.dimo.board.gamma.GammaPrefs
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.geo.GridType
import com.wanontech.helper.log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import kotlin.time.ExperimentalTime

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
        preferences[PREFS_SHOW_OUTLINE] = showOutline
      }
      prefs.map.run {
        preferences[PREFS_MAP_TYPE] = type.name
        preferences[PREFS_GRID_TYPE] =
          if (defaults.featExperimental) gridType.name else GridType.Square.name
        preferences[PREFS_MAP_ZOOM] = zoom
        preferences[PREFS_MAP_CENTER_MODE] = centerMode.name
        preferences[PREFS_MAP_LAST_LAT] = lastLocation.latitude
        preferences[PREFS_MAP_LAST_LNG] = lastLocation.longitude
      }
      prefs.board.run {
        preferences[PREFS_PAYLOAD_POSITION] = payloadPosition.name
        preferences[PREFS_AUTO_TARGETING] = autoTargeting
        preferences[PREFS_ARFCNS] = jsonSerde.encodeToString(arfcns)
        preferences[PREFS_MODULE_EARFCNS] =
          jsonSerde.encodeToString(earfcns.mapValues { (_, v) -> v.filterNot { it.band == Band.Unspecified } })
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
      prefs.cloudData.run {
        preferences[PREFS_CLOUD_DATA_ENDPOINT] = endpoint
        preferences[PREFS_CLOUD_DATA_SUBJECT] = subject
        preferences[PREFS_CLOUD_DATA_CREDENTIAL] = credential
        preferences[PREFS_CLOUD_DATA_ENABLED] = enabled
      }
      prefs.engineering.run {
        preferences[PREFS_ENGINEERING_ENABLED] = engineeringEnabled
        preferences[PREFS_MOCK_BOARD_TYPE] = mockBoardType.name
        preferences[PREFS_FLOATING] = floatingEnabled
        preferences[PREFS_VERBOSE_LOGGING] = verboseLogging
      }
      prefs.arfcnPresets.run {
        preferences[PREFS_ARFCN_PRESETS] = jsonSerde.encodeToString(this)
      }
      prefs.frameOffsets.run {
        preferences[PREFS_FRAME_OFFSET_PRESETS] = jsonSerde.encodeToString(this)
      }
      prefs.gammaPrefs.run {
        preferences[PREFS_GAMMA] = jsonSerde.encodeToString(this)
      }
    }

  @OptIn(ExperimentalTime::class)
  private fun mapUserPreferences(preferences: Preferences) =
    UserPreferences(
      ui =
        UserPreferences.Ui(
          theme = UserPreferences.Theme.of(preferences[PREFS_THEME]),
          language = UserPreferences.Language.of(preferences[PREFS_LANGUAGE]),
          layout = UserPreferences.Layout.of(preferences[PREFS_LAYOUT]),
          showOutline = preferences[PREFS_SHOW_OUTLINE] ?: false,
        ),
      map =
        UserPreferences.MapOptions(
          type = UserPreferences.MapType.of(preferences[PREFS_MAP_TYPE]),
          gridType = GridType.of(preferences[PREFS_GRID_TYPE]),
          zoom = preferences[PREFS_MAP_ZOOM] ?: DEFAULT_ZOOM_LEVEL,
          centerMode = UserPreferences.CenterMode.of(preferences[PREFS_MAP_CENTER_MODE]),
          lastLocation =
            Location(
              latitude = preferences[PREFS_MAP_LAST_LAT] ?: defaults.defaultCenter.latitude,
              longitude = preferences[PREFS_MAP_LAST_LNG] ?: defaults.defaultCenter.longitude,
            ),
        ),
      board =
        UserPreferences.Board(
          payloadPosition = PayloadPosition.of(preferences[PREFS_PAYLOAD_POSITION]),
          autoTargeting = preferences[PREFS_AUTO_TARGETING] ?: true,
          arfcns =
            jsonSerde
              .decodeFromString<List<SysArfcn>>(preferences[PREFS_ARFCNS] ?: "[]")
              .let { it + List(4 - it.size) { SysArfcn.None } },
          earfcns =
            jsonSerde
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
            UserPreferences.Board.Alpha(
              ssiSource = UserPreferences.SsiSource.of(preferences[PREFS_ALPHA_SSI_SOURCE]),
              ssiTdd = preferences[PREFS_ALPHA_SSI_TDD] ?: DEF_ALPHA_SSI_TDD,
              ssiFdd = preferences[PREFS_ALPHA_SSI_FDD] ?: DEF_ALPHA_SSI_FDD,
            ),
          beta =
            UserPreferences.Board.Beta(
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
      cloudData =
        UserPreferences.CloudData(
          enabled = defaults.cloudData.featEnabled && preferences[PREFS_CLOUD_DATA_ENABLED] ?: false,
          endpoint = preferences[PREFS_CLOUD_DATA_ENDPOINT] ?: defaults.cloudData.endpoint,
          subject = preferences[PREFS_CLOUD_DATA_SUBJECT] ?: defaults.cloudData.subject ?: "",
          credential =
            preferences[PREFS_CLOUD_DATA_CREDENTIAL] ?: defaults.cloudData.credential
              ?: "",
        ),
      engineering =
        UserPreferences.Engineering(
          engineeringEnabled = preferences[PREFS_ENGINEERING_ENABLED] ?: false,
          mockBoardType = MountableType.from(preferences[PREFS_MOCK_BOARD_TYPE] ?: "gamma"),
          floatingEnabled = preferences[PREFS_FLOATING] ?: true,
          verboseLogging = preferences[PREFS_VERBOSE_LOGGING] ?: false,
        ),
      arfcnPresets =
        preferences[PREFS_ARFCN_PRESETS]?.let { jsonSerde.decodeFromString(it) }
          ?: arfcnPresets,
      frameOffsets = jsonSerde.decodeFromString(preferences[PREFS_FRAME_OFFSET_PRESETS] ?: "{}"),
      gammaPrefs = preferences[PREFS_GAMMA]?.let { jsonSerde.decodeFromString(it) } ?: GammaPrefs(),
    )
}
