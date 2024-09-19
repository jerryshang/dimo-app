package com.wanontech.dimo.ui.beta

import com.wanontech.dimo.module.beta.MessageTypeLmt
import com.wanontech.dimo.module.beta.SyncMode
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.WorkMode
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
import com.wanontech.dimo.resources.enum_beta_work_mode_controlled
import com.wanontech.dimo.resources.enum_beta_work_mode_periodic_capture
import com.wanontech.dimo.resources.enum_beta_work_mode_redirect
import com.wanontech.dimo.resources.enum_beta_work_mode_repeatedly_capture
import com.wanontech.dimo.resources.enum_beta_work_mode_shielding
import com.wanontech.dimo.resources.enum_beta_work_mode_tracking
import com.wanontech.dimo.resources.enum_lmt_meas_ue_cfg_query
import com.wanontech.dimo.resources.enum_lmt_self_cfg_arfcn_query
import com.wanontech.dimo.resources.enum_mountable_type_fdd
import com.wanontech.dimo.resources.enum_mountable_type_tdd
import com.wanontech.dimo.resources.enum_sync_air
import com.wanontech.dimo.resources.enum_sync_gps
import com.wanontech.dimo.resources.enum_unknown
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Satellite

fun SysMode.stringRes() =
  when (this) {
    SysMode.FDD -> Res.string.enum_mountable_type_fdd
    SysMode.TDD -> Res.string.enum_mountable_type_tdd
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

fun MessageTypeLmt.stringRes() =
  when (this) {
    MessageTypeLmt.LmtToEnbMeasUeCfgQuery -> Res.string.enum_lmt_meas_ue_cfg_query
    MessageTypeLmt.LmtToEnbSelfCfgArfcnQuery -> Res.string.enum_lmt_self_cfg_arfcn_query
    else -> Res.string.enum_unknown
  }

fun WorkMode.stringRes() =
  when (this) {
    WorkMode.RepeatedlyCapture -> Res.string.enum_beta_work_mode_repeatedly_capture
    WorkMode.PeriodicCapture -> Res.string.enum_beta_work_mode_periodic_capture
    WorkMode.Tracking -> Res.string.enum_beta_work_mode_tracking
    WorkMode.Controlled -> Res.string.enum_beta_work_mode_controlled
    WorkMode.Redirect -> Res.string.enum_beta_work_mode_redirect
    WorkMode.Shielding -> Res.string.enum_beta_work_mode_shielding
    WorkMode.Unknown -> Res.string.enum_unknown
  }

fun SyncMode.icon() =
  when (this) {
    SyncMode.Gps -> TablerIcons.Satellite
    SyncMode.Air -> FontAwesomeIcons.Solid.BroadcastTower
    else -> TablerIcons.QuestionMark
  }
