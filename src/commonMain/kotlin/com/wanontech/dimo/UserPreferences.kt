package com.wanontech.dimo

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.DuplexMode
import com.wanontech.dimo.board.alpha.DEF_ALPHA_SSI_FDD
import com.wanontech.dimo.board.alpha.DEF_ALPHA_SSI_SOURCE
import com.wanontech.dimo.board.alpha.DEF_ALPHA_SSI_TDD
import com.wanontech.dimo.board.beta.DEF_BETA_SSI_FDD
import com.wanontech.dimo.board.beta.DEF_BETA_SSI_TDD
import com.wanontech.dimo.board.beta.SysArfcn
import com.wanontech.dimo.board.gamma.GammaPrefs
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.geo.GridType
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_alpha_ssi_source_dl
import com.wanontech.dimo.resources.enum_alpha_ssi_source_ul
import com.wanontech.dimo.resources.enum_lang_chinese
import com.wanontech.dimo.resources.enum_lang_english
import com.wanontech.dimo.resources.enum_lang_system
import com.wanontech.dimo.resources.enum_map_type_normal
import com.wanontech.dimo.resources.enum_map_type_satellite
import com.wanontech.dimo.resources.enum_obscuration_hashing
import com.wanontech.dimo.resources.enum_obscuration_masking
import com.wanontech.dimo.resources.enum_obscuration_none
import com.wanontech.dimo.resources.enum_theme_dark
import com.wanontech.dimo.resources.enum_theme_light
import com.wanontech.dimo.resources.enum_theme_system
import com.wanontech.dimo.resources.enum_vacuum_all
import com.wanontech.dimo.resources.enum_vacuum_metrics
import com.wanontech.dimo.resources.enum_vacuum_none

data class UserPreferences(
  val dummy: Boolean = false,
  val ui: Ui = Ui(),
  val map: MapOptions = MapOptions(),
  val board: Board = Board(),
  val function: Function = Function(),
  val security: Security = Security(),
  val cloudData: CloudData = CloudData(),
  val engineering: Engineering = Engineering(),
  val arfcnPresetDefault: String = "",
  // name to arfcn list
  val arfcnPresets: Map<String, List<Int>> = mapOf(),
  // city to (band, fo)
  val frameOffsets: Map<Band, Int> = emptyMap(),
  val gammaPrefs: GammaPrefs = GammaPrefs(),
) {
  data class Ui(
    val theme: Theme = Theme.System,
    val language: Language = Language.System,
    val layout: Layout = Layout.Next,
    val showOutline: Boolean = false,
  )

  data class MapOptions(
    val type: MapType = MapType.Normal,
    val gridType: GridType = GridType.Square,
    val zoom: Float = DEFAULT_ZOOM_LEVEL,
    val centerMode: CenterMode = CenterMode.Last,
    val lastLocation: Location = defaults.defaultCenter,
  )

  data class Board(
    val payloadPosition: PayloadPosition = PayloadPosition.LEFT_OR_MAIN,
    val autoTargeting: Boolean = true,
    val arfcns: List<SysArfcn> = listOf(),
    val earfcns: Map<DuplexMode, List<SysArfcn>> = mapOf(),
    val ssiScale: SsiScale = SsiScale.Hundred,
    val alpha: Alpha = Alpha(),
    val beta: Beta = Beta(),
  ) {
    data class Alpha(
      val ssiSource: SsiSource = DEF_ALPHA_SSI_SOURCE,
      val ssiTdd: Int = DEF_ALPHA_SSI_TDD,
      val ssiFdd: Int = DEF_ALPHA_SSI_FDD,
    )

    data class Beta(
      val ssiTdd: Int = DEF_BETA_SSI_TDD,
      val ssiFdd: Int = DEF_BETA_SSI_FDD,
    )
  }

  data class Function(
    val vibrationEnabled: Boolean = false,
    val soundEnabled: Boolean = false,
    val probabilityEnabled: Boolean = false,
    val suggestionEnabled: Boolean = false,
  )

  data class Security(
    val vacuumMode: VacuumMode = VacuumMode.None,
    val obscurationMode: ObscurationMode = ObscurationMode.None,
    val passcode: String = "",
  )

  data class CloudData(
    val enabled: Boolean = false,
    val endpoint: String = defaults.cloudData.endpoint,
    val subject: String = defaults.cloudData.subject ?: "",
    val credential: String = defaults.cloudData.credential ?: "",
  )

  data class Engineering(
    val engineeringEnabled: Boolean = false,
    val mockBoardType: MountableType = MountableType.Unspecified,
    val floatingEnabled: Boolean = true,
    val verboseLogging: Boolean = false,
  )

  companion object {
    val None = UserPreferences(dummy = true)
  }

  object Keys {
    // ui
    val PREFS_THEME = stringPreferencesKey("theme")
    val PREFS_LANGUAGE = stringPreferencesKey("language")
    val PREFS_LAYOUT = stringPreferencesKey("layout")
    val PREFS_SHOW_OUTLINE = booleanPreferencesKey("show_outline")

    // map
    val PREFS_MAP_TYPE = stringPreferencesKey("map_type")
    val PREFS_GRID_TYPE = stringPreferencesKey("grid_type")
    val PREFS_MAP_ZOOM = floatPreferencesKey("map_zoom")
    val PREFS_MAP_CENTER_MODE = stringPreferencesKey("map_center_mode")
    val PREFS_MAP_LAST_LAT = floatPreferencesKey("map_last_lat")
    val PREFS_MAP_LAST_LNG = floatPreferencesKey("map_last_lng")

    // board
    val PREFS_PAYLOAD_POSITION = stringPreferencesKey("payload_position")
    val PREFS_AUTO_TARGETING = booleanPreferencesKey("auto_targeting")
    val PREFS_ARFCNS = stringPreferencesKey("arfcns")
    val PREFS_MODULE_EARFCNS = stringPreferencesKey("earfcns")
    val PREFS_SSI_SCALE = stringPreferencesKey("ssi_scale")
    val PREFS_ALPHA_SSI_SOURCE = stringPreferencesKey("alpha_ssi_source")
    val PREFS_ALPHA_SSI_TDD = intPreferencesKey("alpha_ssi_tdd")
    val PREFS_ALPHA_SSI_FDD = intPreferencesKey("alpha_ssi_fdd")
    val PREFS_BETA_SSI_TDD = intPreferencesKey("beta_ssi_tdd")
    val PREFS_BETA_SSI_FDD = intPreferencesKey("beta_ssi_fdd")

    // function
    val PREFS_VIBRATION = booleanPreferencesKey("vibration")
    val PREFS_SOUND = booleanPreferencesKey("sound")
    val PREFS_PROBABILITY = booleanPreferencesKey("probability")
    val PREFS_SUGGESTION = booleanPreferencesKey("suggestion")

    // security
    val PREFS_VACUUM_MODE = stringPreferencesKey("vacuum_mode")
    val PREFS_OBSCURATION_MODE = stringPreferencesKey("obscuration_mode")
    val PREFS_PASSCODE = stringPreferencesKey("passcode")

    // cloud data
    val PREFS_CLOUD_DATA_ENABLED = booleanPreferencesKey("cloud_data_active")
    val PREFS_CLOUD_DATA_ENDPOINT = stringPreferencesKey("cloud_data_endpoint")
    val PREFS_CLOUD_DATA_SUBJECT = stringPreferencesKey("cloud_data_subject")
    val PREFS_CLOUD_DATA_CREDENTIAL = stringPreferencesKey("cloud_data_credential")

    // engineering
    val PREFS_ENGINEERING_ENABLED = booleanPreferencesKey("engineering")
    val PREFS_MOCK_BOARD_TYPE = stringPreferencesKey("mock_board_type")
    val PREFS_FLOATING = booleanPreferencesKey("floating")
    val PREFS_VERBOSE_LOGGING = booleanPreferencesKey("verbose_logging")

    // extra
    val PREFS_ARFCN_PRESETS = stringPreferencesKey("arfcn_presets")
    val PREFS_FRAME_OFFSET_PRESETS = stringPreferencesKey("fo_presets")

    // board
    val PREFS_GAMMA = stringPreferencesKey("gamma")
  }

  enum class Theme {
    System,
    Light,
    Dark,
    ;

    companion object {
      fun of(name: String?) = Theme.entries.firstOrNull { it.name == name } ?: System
    }

    val stringRes
      get() =
        when (this) {
          System -> Res.string.enum_theme_system
          Light -> Res.string.enum_theme_light
          Dark -> Res.string.enum_theme_dark
        }
  }

  enum class Language {
    System,
    Chinese,
    English,
    ;

    companion object {
      fun of(name: String?) = Language.entries.firstOrNull { it.name == name } ?: System
    }

    fun stringRes() =
      when (this) {
        System -> Res.string.enum_lang_system
        Chinese -> Res.string.enum_lang_chinese
        English -> Res.string.enum_lang_english
      }
  }

  enum class Layout {
    Default,
    Next,
    ;

    companion object {
      fun of(name: String?) = Layout.entries.firstOrNull { it.name == name } ?: Next
    }
  }

  enum class MapType(
    // matches amap constant
    val code: Int,
  ) {
    Normal(1),
    Satellite(2),
    ;

    companion object {
      fun of(name: String?) = MapType.entries.firstOrNull { it.name == name } ?: Satellite

      fun of(code: Int?) = MapType.entries.firstOrNull { it.code == code } ?: Satellite
    }

    fun stringRes() =
      when (this) {
        Normal -> Res.string.enum_map_type_normal
        Satellite -> Res.string.enum_map_type_satellite
      }
  }

  enum class CenterMode {
    Last,
    Rc,
    ;

    companion object {
      fun of(name: String?) = CenterMode.entries.firstOrNull { it.name == name } ?: Last
    }
  }

  enum class VacuumMode {
    None,
    All,
    KeepSubjects,
    ;

    companion object {
      fun of(name: String?) = VacuumMode.entries.firstOrNull { it.name == name } ?: None
    }

    fun stringRes() =
      when (this) {
        None -> Res.string.enum_vacuum_none
        All -> Res.string.enum_vacuum_all
        KeepSubjects -> Res.string.enum_vacuum_metrics
      }
  }

  enum class ObscurationMode {
    None,
    Masking,
    Hashing,
    ;

    companion object {
      fun of(name: String?) = ObscurationMode.entries.firstOrNull { it.name == name } ?: None
    }

    fun stringRes() =
      when (this) {
        None -> Res.string.enum_obscuration_none
        Masking -> Res.string.enum_obscuration_masking
        Hashing -> Res.string.enum_obscuration_hashing
      }
  }

  enum class SsiScale(
    val max: Int,
  ) {
    Hundred(100),
    Thousand(1000),
    ;

    companion object {
      fun of(name: String?) = SsiScale.entries.firstOrNull { it.name == name } ?: Hundred
    }
  }

  enum class SsiSource {
    Ul,
    Dl,
    ;

    companion object {
      fun of(name: String?) = SsiSource.entries.firstOrNull { it.name == name } ?: Ul
    }

    fun stringRes() =
      when (this) {
        Ul -> Res.string.enum_alpha_ssi_source_ul
        Dl -> Res.string.enum_alpha_ssi_source_dl
      }
  }
}
