package com.wanontech.dimo

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.UserPreferences.ThemeMode.System
import com.wanontech.dimo.cloud.DEF_CLOUD_API
import com.wanontech.dimo.cloud.DEF_CLOUD_TOKEN
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.beta.SysArfcn
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_lang_chinese
import com.wanontech.dimo.resources.enum_lang_english
import com.wanontech.dimo.resources.enum_lang_system
import com.wanontech.dimo.resources.enum_theme_dark
import com.wanontech.dimo.resources.enum_theme_light
import com.wanontech.dimo.resources.enum_theme_system
import com.wanontech.helper.dummyUuid

data class UserPreferences(
  val dummy: Boolean = false,
  val general: General = General(),
  val module: Module = Module(),
  val data: Data = Data(),
  val internal: Internal = Internal(),
  val experimental: Experimental = Experimental(),
) {
  data class General(
    val themeMode: ThemeMode = ThemeMode.System,
    val language: Language = Language.System,
    val enableVibration: Boolean = false,
  )

  data class Module(
    val autoTargeting: Boolean = true,
    val payloadPosition: PayloadPosition = PayloadPosition.LEFT_OR_MAIN,
    val arfcns: List<SysArfcn> = listOf(),
    val earfcns: Map<DuplexMode, List<SysArfcn>> = mapOf(),
  )

  data class Data(
    val autoMission: Boolean = true,
    val lastMissionId: Uuid = dummyUuid,
    val autoVacuum: Boolean = false,
    val encryption: Boolean = true,
    val cloudEnabled: Boolean = false,
    val cloudApi: String = DEF_CLOUD_API,
    val cloudToken: String = DEF_CLOUD_TOKEN,
  )

  data class Experimental(
    val enableEstimate: Boolean = false,
    val enableEngineering: Boolean = false,
  )

  data class Internal(
    val enableInternalMode: Boolean = false,
    val mockModuleType: ModuleType = ModuleType.Unspecified,
  )

  companion object {
    val None = UserPreferences(dummy = true)
  }

  object Keys {
    val PREFS_THEME_MODE = stringPreferencesKey("theme_mode")
    val PREFS_LANGUAGE = stringPreferencesKey("lang_code")
    val PREFS_ENABLE_VIBRATION = booleanPreferencesKey("enable_vibration")

    // module
    val PREFS_MODULE_AUTO_TARGETING = booleanPreferencesKey("module_auto_targeting")
    val PREFS_PAYLOAD_POSITION = stringPreferencesKey("payload_position")
    val PREFS_ARFCNS = stringPreferencesKey("arfcns")
    val PREFS_MODULE_EARFCNS = stringPreferencesKey("earfcns")

    val PREFS_DATA_AUTO_MISSION = booleanPreferencesKey("data_auto_mission")
    val PREFS_DATA_LAST_MISSION_ID = stringPreferencesKey("data_last_mission_id")
    val PREFS_DATA_AUTO_VACUUM = booleanPreferencesKey("data_auto_vacuum")
    val PREFS_DATA_ENCRYPTION = booleanPreferencesKey("data_encryption")
    val PREFS_DATA_CLOUD_ENABLED = booleanPreferencesKey("data_cloud_enabled")
    val PREFS_DATA_CLOUD_API = stringPreferencesKey("data_cloud_api")
    val PREFS_DATA_CLOUD_TOKEN = stringPreferencesKey("data_cloud_token")

    val PREFS_MOCK_MODULE_TYPE = stringPreferencesKey("mock_module_type")
    val PREFS_ENABLE_ESTIMATE = booleanPreferencesKey("enable_estimate")
    val PREFS_ENABLE_ENGINEERING = booleanPreferencesKey("enable_engineering")
  }

  enum class ThemeMode {
    System,
    Light,
    Dark,
    ;

    companion object {
      fun of(name: String?) = ThemeMode.entries.firstOrNull { it.name == name } ?: System
    }

    fun stringRes() =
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
}
