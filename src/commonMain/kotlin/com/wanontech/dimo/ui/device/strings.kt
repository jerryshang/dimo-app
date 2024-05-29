@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.device
import com.wanontech.dimo.MR
import com.wanontech.dimo.domain.Device

fun Device.LicenseState.stringRes() =
  when (this) {
    Device.LicenseState.Valid -> MR.strings.enum_license_state_valid
    Device.LicenseState.Expired -> MR.strings.enum_license_state_expired
    Device.LicenseState.Invalid -> MR.strings.enum_license_state_invalid
    Device.LicenseState.Unknown -> MR.strings.enum_unknown
  }
