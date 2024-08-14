package com.wanontech.dimo.ui.prefs

import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.ModuleType.ALPHA
import com.wanontech.dimo.domain.ModuleType.BETA
import com.wanontech.dimo.domain.ModuleType.Unspecified
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_mock_module_alpha
import com.wanontech.dimo.resources.enum_mock_module_beta
import com.wanontech.dimo.resources.enum_mock_module_unspecified
import com.wanontech.dimo.resources.enum_unknown

fun ModuleType.stringRes() =
  when (this) {
    ALPHA -> Res.string.enum_mock_module_alpha
    BETA -> Res.string.enum_mock_module_beta
    Unspecified -> Res.string.enum_mock_module_unspecified
    else -> Res.string.enum_unknown
  }
