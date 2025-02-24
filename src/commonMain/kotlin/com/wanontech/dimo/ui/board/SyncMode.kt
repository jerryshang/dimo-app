package com.wanontech.dimo.ui.board

import com.wanontech.dimo.module.SyncSource

val SyncSource.iconName
  get() =
    when (this) {
      SyncSource.Free -> "hourglass"
      SyncSource.Gps -> "satellite"
      SyncSource.Air -> "transmission-lte"
      else -> "warning--alt-inverted"
    }
