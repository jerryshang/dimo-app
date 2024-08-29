package com.wanontech.dimo.ui.prefs

import com.wanontech.dimo.module.ModuleMode
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_mock_module_alpha
import com.wanontech.dimo.resources.enum_mock_module_beta
import com.wanontech.dimo.resources.enum_mock_module_unspecified
import com.wanontech.dimo.resources.enum_unknown

fun ModuleMode.stringRes() =
  when (this) {
    ModuleMode.Alpha -> Res.string.enum_mock_module_alpha
    ModuleMode.Beta -> Res.string.enum_mock_module_beta
    ModuleMode.Unspecified -> Res.string.enum_mock_module_unspecified
    else -> Res.string.enum_unknown
  }
