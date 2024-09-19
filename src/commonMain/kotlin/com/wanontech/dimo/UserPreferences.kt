package com.wanontech.dimo

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wanontech.dimo.cloud.DEF_CLOUD_TOKEN
import com.wanontech.dimo.cloud.DEF_CLOUD_URL
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.DEF_ALPHA_SSI_FDD
import com.wanontech.dimo.module.alpha.DEF_ALPHA_SSI_SOURCE
import com.wanontech.dimo.module.alpha.DEF_ALPHA_SSI_TDD
import com.wanontech.dimo.module.beta.DEF_BETA_SSI_FDD
import com.wanontech.dimo.module.beta.DEF_BETA_SSI_TDD
import com.wanontech.dimo.module.beta.SysArfcn
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_alpha_ssi_source_dl
import com.wanontech.dimo.resources.enum_alpha_ssi_source_ul
import com.wanontech.dimo.resources.enum_lang_chinese
import com.wanontech.dimo.resources.enum_lang_english
import com.wanontech.dimo.resources.enum_lang_system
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
  val module: Module = Module(),
  val function: Function = Function(),
  val security: Security = Security(),
  val cloud: Cloud = Cloud(),
  val engineering: Engineering = Engineering(),
) {
  data class Ui(
    val theme: Theme = Theme.System,
    val language: Language = Language.System,
    val layout: Layout = Layout.Default,
  )

  data class Module(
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

  data class Cloud(
    val cloudUrl: String = DEF_CLOUD_URL,
    val cloudToken: String = DEF_CLOUD_TOKEN,
    val uploadEnabled: Boolean = false,
    val syncConfig: String = "{}",
  )

  data class Engineering(
    val engineeringEnabled: Boolean = false,
    val mockMountable: MountableType = MountableType.Unspecified,
    val floatingEnabled: Boolean = false,
  )

  companion object {
    val None = UserPreferences(dummy = true)
  }

  object Keys {
    // ui
    val PREFS_THEME = stringPreferencesKey("theme")
    val PREFS_LANGUAGE = stringPreferencesKey("language")
    val PREFS_LAYOUT = stringPreferencesKey("layout")

    // module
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

    // cloud
    val PREFS_CLOUD_URL = stringPreferencesKey("cloud_url")
    val PREFS_CLOUD_TOKEN = stringPreferencesKey("cloud_token")
    val PREFS_UPLOAD_ENABLED = booleanPreferencesKey("upload_enabled")
    val PREFS_SYNC_CONFIG = stringPreferencesKey("sync_config")

    // engineering
    val PREFS_ENGINEERING_ENABLED = booleanPreferencesKey("engineering")
    val PREFS_MOCK_MOUNTABLE = stringPreferencesKey("mock_mountable")
    val PREFS_FLOATING = booleanPreferencesKey("floating")
  }

  enum class Theme {
    System,
    Light,
    Dark,
    ;

    companion object {
      fun of(name: String?) = Theme.entries.firstOrNull { it.name == name } ?: System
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

  enum class Layout {
    Default,
    Next,
    ;

    companion object {
      fun of(name: String?) = Layout.entries.firstOrNull { it.name == name } ?: Default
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
      const val BASE = 100.0f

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
