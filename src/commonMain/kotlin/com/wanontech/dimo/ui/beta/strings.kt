@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.beta

import com.wanontech.dimo.module.beta.SyncMode
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.enb.MessageStateInd
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_beta_activate_failed
import com.wanontech.dimo.resources.enum_beta_activate_success
import com.wanontech.dimo.resources.enum_beta_activating
import com.wanontech.dimo.resources.enum_beta_air_sync_failed
import com.wanontech.dimo.resources.enum_beta_air_sync_success
import com.wanontech.dimo.resources.enum_beta_air_syncing
import com.wanontech.dimo.resources.enum_beta_deactivated
import com.wanontech.dimo.resources.enum_beta_deactivating
import com.wanontech.dimo.resources.enum_beta_gps_sync_failed
import com.wanontech.dimo.resources.enum_beta_gps_sync_success
import com.wanontech.dimo.resources.enum_beta_gps_syncing
import com.wanontech.dimo.resources.enum_beta_justify_begin
import com.wanontech.dimo.resources.enum_beta_justify_done
import com.wanontech.dimo.resources.enum_beta_justifying
import com.wanontech.dimo.resources.enum_beta_scan_failed
import com.wanontech.dimo.resources.enum_beta_scan_success
import com.wanontech.dimo.resources.enum_beta_scanning
import com.wanontech.dimo.resources.enum_fdd
import com.wanontech.dimo.resources.enum_sync_air
import com.wanontech.dimo.resources.enum_sync_gps
import com.wanontech.dimo.resources.enum_tdd
import com.wanontech.dimo.resources.enum_unknown

fun SysMode.stringRes() =
  when (this) {
    SysMode.FDD -> Res.string.enum_fdd
    SysMode.TDD -> Res.string.enum_tdd
    SysMode.Unknown -> Res.string.enum_unknown
  }

fun SyncMode.stringRes() =
  when (this) {
    SyncMode.Air -> Res.string.enum_sync_air
    SyncMode.Gps -> Res.string.enum_sync_gps
    SyncMode.Unknown -> Res.string.enum_unknown
  }

fun MessageStateInd.EnbState.stringRes() =
  when (this) {
    MessageStateInd.EnbState.AirSyncSuccess -> Res.string.enum_beta_air_sync_success
    MessageStateInd.EnbState.AirSyncFailed -> Res.string.enum_beta_air_sync_failed
    MessageStateInd.EnbState.GpsSyncSuccess -> Res.string.enum_beta_gps_sync_success
    MessageStateInd.EnbState.GpsSyncFailed -> Res.string.enum_beta_gps_sync_failed
    MessageStateInd.EnbState.ScanSuccess -> Res.string.enum_beta_scan_success
    MessageStateInd.EnbState.ScanFailed -> Res.string.enum_beta_scan_failed
    MessageStateInd.EnbState.ActivateSuccess -> Res.string.enum_beta_activate_success
    MessageStateInd.EnbState.ActivateFailed -> Res.string.enum_beta_activate_failed
    MessageStateInd.EnbState.Deactivated -> Res.string.enum_beta_deactivated
    MessageStateInd.EnbState.AirSyncing -> Res.string.enum_beta_air_syncing
    MessageStateInd.EnbState.GpsSyncing -> Res.string.enum_beta_gps_syncing
    MessageStateInd.EnbState.Scanning -> Res.string.enum_beta_scanning
    MessageStateInd.EnbState.Activating -> Res.string.enum_beta_activating
    MessageStateInd.EnbState.Deactivating -> Res.string.enum_beta_deactivating
    MessageStateInd.EnbState.JustifyBegin -> Res.string.enum_beta_justify_begin
    MessageStateInd.EnbState.Justifying -> Res.string.enum_beta_justifying
    MessageStateInd.EnbState.JustifyDone -> Res.string.enum_beta_justify_done
    else -> Res.string.enum_unknown
  }
