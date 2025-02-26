package com.wanontech.dimo.ui.home

import androidx.compose.runtime.Composable
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_license_state_expired
import com.wanontech.dimo.resources.enum_license_state_invalid
import com.wanontech.dimo.resources.enum_license_state_valid
import com.wanontech.dimo.resources.enum_position_external
import com.wanontech.dimo.resources.enum_position_left_main
import com.wanontech.dimo.resources.enum_position_right
import com.wanontech.dimo.resources.enum_position_up
import com.wanontech.dimo.resources.enum_unknown
import com.wanontech.dimo.resources.enum_unspecified
import dev.tireless.meh.theme.MehTheme

fun Device.LicenseState.stringRes() =
  when (this) {
    Device.LicenseState.Valid -> Res.string.enum_license_state_valid
    Device.LicenseState.Expired -> Res.string.enum_license_state_expired
    Device.LicenseState.Invalid -> Res.string.enum_license_state_invalid
    Device.LicenseState.Unknown -> Res.string.enum_unknown
  }

fun PayloadPosition.stringRes() =
  when (this) {
    PayloadPosition.LEFT_OR_MAIN -> Res.string.enum_position_left_main
    PayloadPosition.RIGHT -> Res.string.enum_position_right
    PayloadPosition.UP -> Res.string.enum_position_up
    PayloadPosition.EXTERNAL -> Res.string.enum_position_external
    PayloadPosition.Unspecified -> Res.string.enum_unspecified
  }

@Composable
fun Device.DeviceState.color() =
  when (this) {
    Device.DeviceState.Active -> MehTheme.colors.iconPrimary
    Device.DeviceState.Inactive -> MehTheme.colors.iconSecondary
    Device.DeviceState.Unknown -> MehTheme.colors.iconDisabled
  }
