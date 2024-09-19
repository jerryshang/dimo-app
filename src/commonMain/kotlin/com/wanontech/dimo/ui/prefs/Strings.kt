package com.wanontech.dimo.ui.prefs

import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.module.MockMode
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_mock_mode_demonstration
import com.wanontech.dimo.resources.enum_mock_mode_disabled
import com.wanontech.dimo.resources.enum_mock_mode_goldfinger
import com.wanontech.dimo.resources.enum_mock_module_alpha
import com.wanontech.dimo.resources.enum_mock_module_beta
import com.wanontech.dimo.resources.enum_mock_module_fdd
import com.wanontech.dimo.resources.enum_mock_module_tdd
import com.wanontech.dimo.resources.enum_mock_module_unspecified
import com.wanontech.dimo.resources.enum_unknown

fun MockMode.stringRes() =
  when (this) {
    MockMode.Disabled -> Res.string.enum_mock_mode_disabled
    MockMode.Demonstration -> Res.string.enum_mock_mode_demonstration
    MockMode.Goldfinger -> Res.string.enum_mock_mode_goldfinger
  }

fun MountableType.stringRes() =
  when (this) {
    MountableType.Alpha -> Res.string.enum_mock_module_alpha
    MountableType.Tdd -> Res.string.enum_mock_module_tdd
    MountableType.Fdd -> Res.string.enum_mock_module_fdd
    MountableType.Beta -> Res.string.enum_mock_module_beta
    MountableType.Unspecified -> Res.string.enum_mock_module_unspecified
    else -> Res.string.enum_unknown
  }
