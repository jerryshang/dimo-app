package com.wanontech.dimo.ui.gamma

import com.wanontech.dimo.board.gamma.AirSyncState
import com.wanontech.dimo.board.gamma.GnbState
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_gamma_air_sync_state_failed
import com.wanontech.dimo.resources.enum_gamma_air_sync_state_idle
import com.wanontech.dimo.resources.enum_gamma_air_sync_state_success
import com.wanontech.dimo.resources.enum_gamma_gnb_state_catching
import com.wanontech.dimo.resources.enum_gamma_gnb_state_config_failed
import com.wanontech.dimo.resources.enum_gamma_gnb_state_configuring
import com.wanontech.dimo.resources.enum_gamma_gnb_state_controlling
import com.wanontech.dimo.resources.enum_gamma_gnb_state_idle
import com.wanontech.dimo.resources.enum_gamma_gnb_state_scanning
import com.wanontech.dimo.resources.enum_gamma_gnb_state_stopping
import com.wanontech.dimo.resources.enum_gamma_gnb_state_tracing
import com.wanontech.dimo.resources.enum_gamma_gnb_state_upgrading
import com.wanontech.dimo.resources.enum_unknown

fun GnbState.stringRes() =
  when (this) {
    GnbState.Idle -> Res.string.enum_gamma_gnb_state_idle
    GnbState.Updating -> Res.string.enum_gamma_gnb_state_upgrading
    GnbState.Catching -> Res.string.enum_gamma_gnb_state_catching
    GnbState.Tracing -> Res.string.enum_gamma_gnb_state_tracing
    GnbState.Controlling -> Res.string.enum_gamma_gnb_state_controlling
    GnbState.Stopping -> Res.string.enum_gamma_gnb_state_stopping
    GnbState.Configuring -> Res.string.enum_gamma_gnb_state_configuring
    GnbState.ConfigFailed -> Res.string.enum_gamma_gnb_state_config_failed
    GnbState.Scanning -> Res.string.enum_gamma_gnb_state_scanning
    GnbState.Unknown -> Res.string.enum_unknown
  }

fun AirSyncState.stringRes() =
  when (this) {
    AirSyncState.Idle -> Res.string.enum_gamma_air_sync_state_idle
    AirSyncState.Success -> Res.string.enum_gamma_air_sync_state_success
    AirSyncState.Failed -> Res.string.enum_gamma_air_sync_state_failed
    AirSyncState.Unknown -> Res.string.enum_unknown
  }
