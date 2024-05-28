@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.beta

import com.wanontech.dimo.MR
import com.wanontech.dimo.module.beta.SyncMode
import com.wanontech.dimo.module.beta.SysMode

fun SysMode.stringRes() =
  when (this) {
    SysMode.FDD -> MR.strings.enum_fdd
    SysMode.TDD -> MR.strings.enum_tdd
    SysMode.Unknown -> MR.strings.enum_unknown
  }

fun SyncMode.stringRes() =
  when (this) {
    SyncMode.Air -> MR.strings.enum_sync_air
    SyncMode.Gps -> MR.strings.enum_sync_gps
    SyncMode.Unknown -> MR.strings.enum_unknown
  }
