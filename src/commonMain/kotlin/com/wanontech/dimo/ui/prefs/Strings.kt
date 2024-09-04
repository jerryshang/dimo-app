package com.wanontech.dimo.ui.prefs

import com.wanontech.dimo.module.MockMode
import com.wanontech.dimo.module.ModuleProvider
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_mock_mode_cheat
import com.wanontech.dimo.resources.enum_mock_mode_disabled
import com.wanontech.dimo.resources.enum_mock_mode_simulation
import com.wanontech.dimo.resources.enum_mock_module_alpha
import com.wanontech.dimo.resources.enum_mock_module_beta
import com.wanontech.dimo.resources.enum_mock_module_fdd
import com.wanontech.dimo.resources.enum_mock_module_tdd
import com.wanontech.dimo.resources.enum_mock_module_unspecified
import com.wanontech.dimo.resources.enum_unknown

fun ModuleProvider.stringRes() =
  when (this) {
    ModuleProvider.Alpha -> Res.string.enum_mock_module_alpha
    ModuleProvider.Tdd -> Res.string.enum_mock_module_tdd
    ModuleProvider.Fdd -> Res.string.enum_mock_module_fdd
    ModuleProvider.Beta -> Res.string.enum_mock_module_beta
    ModuleProvider.Unspecified -> Res.string.enum_mock_module_unspecified
    else -> Res.string.enum_unknown
  }

fun MockMode.stringRes() =
  when (this) {
    MockMode.Disabled -> Res.string.enum_mock_mode_disabled
    MockMode.Demonstration -> Res.string.enum_mock_mode_simulation
    MockMode.Goldfinger -> Res.string.enum_mock_mode_cheat
  }
