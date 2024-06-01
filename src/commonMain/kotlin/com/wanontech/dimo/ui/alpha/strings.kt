@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.alpha

import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.resources.Res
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
