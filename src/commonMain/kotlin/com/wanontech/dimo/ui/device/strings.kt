@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.device

import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_license_state_expired
import com.wanontech.dimo.resources.enum_license_state_invalid
import com.wanontech.dimo.resources.enum_license_state_valid
import com.wanontech.dimo.resources.enum_unknown

fun Device.LicenseState.stringRes() =
  when (this) {
    Device.LicenseState.Valid -> Res.string.enum_license_state_valid
    Device.LicenseState.Expired -> Res.string.enum_license_state_expired
    Device.LicenseState.Invalid -> Res.string.enum_license_state_invalid
    Device.LicenseState.Unknown -> Res.string.enum_unknown
  }
