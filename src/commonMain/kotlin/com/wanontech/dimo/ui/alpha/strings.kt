@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.alpha

import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.module.alpha.enb.MessageSendDlSniffer
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_sniffer_state_initial_sync_failed
import com.wanontech.dimo.resources.enum_sniffer_state_initial_sync_success
import com.wanontech.dimo.resources.enum_sniffer_state_periodic_sync_failed
import com.wanontech.dimo.resources.enum_sniffer_state_periodic_sync_success
import com.wanontech.dimo.resources.enum_sniffer_state_pre_periodic_sync_failed
import com.wanontech.dimo.resources.enum_sniffer_state_pre_periodic_sync_success
import com.wanontech.dimo.resources.enum_sync_air
import com.wanontech.dimo.resources.enum_sync_free
import com.wanontech.dimo.resources.enum_sync_gps
import com.wanontech.dimo.resources.enum_unknown

fun SyncMode.stringRes() =
  when (this) {
    SyncMode.Free -> Res.string.enum_sync_free
    SyncMode.Gps -> Res.string.enum_sync_gps
    SyncMode.Sniffer -> Res.string.enum_sync_air
    SyncMode.Unknown -> Res.string.enum_unknown
    SyncMode.WebConfig -> TODO()
    SyncMode.Follow -> TODO()
  }

fun MessageSendDlSniffer.SyncStatus.stringRes() =
  when (this) {
    MessageSendDlSniffer.SyncStatus.InitialSyncFailed -> Res.string.enum_sniffer_state_initial_sync_failed
    MessageSendDlSniffer.SyncStatus.InitialSyncSuccess -> Res.string.enum_sniffer_state_initial_sync_success
    MessageSendDlSniffer.SyncStatus.PrePeriodicSyncFailed -> Res.string.enum_sniffer_state_pre_periodic_sync_failed
    MessageSendDlSniffer.SyncStatus.PrePeriodicSyncSuccess -> Res.string.enum_sniffer_state_pre_periodic_sync_success
    MessageSendDlSniffer.SyncStatus.PeriodicSyncFailed -> Res.string.enum_sniffer_state_periodic_sync_failed
    MessageSendDlSniffer.SyncStatus.PeriodicSyncSuccess -> Res.string.enum_sniffer_state_periodic_sync_success
    MessageSendDlSniffer.SyncStatus.Unknown -> Res.string.enum_unknown
  }
