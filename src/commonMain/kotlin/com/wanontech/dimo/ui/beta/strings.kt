@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.beta

import com.wanontech.dimo.module.beta.SyncMode
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.resources.Res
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
