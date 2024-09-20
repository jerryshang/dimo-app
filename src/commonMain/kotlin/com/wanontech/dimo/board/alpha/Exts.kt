package com.wanontech.dimo.board.alpha

import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.SyncMode
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvStartRf
import com.wanontech.dimo.module.alpha.ap.MessageRecvWorkModeConfig
import io.github.aakira.napier.Napier
import com.wanontech.dimo.module.alpha.SyncMode as AlphaSyncMode

fun Board.BoardAlpha.toggleRf(enqueue: (MessageContent) -> Unit) {
  enqueue(
    MessageAlpha(
      RecvPktType.RecvStartRf,
      MessageRecvStartRf(rfEnable = rfStatus != RfStatus.On),
    ),
  )
}

fun Board.BoardAlpha.setSyncMode(
  mode: SyncMode,
  enqueue: (MessageContent) -> Unit,
) {
  val syncMode: AlphaSyncMode =
    when (mode) {
      SyncMode.Gps -> AlphaSyncMode.Gps
      SyncMode.Air -> AlphaSyncMode.Sniffer
      SyncMode.Free -> AlphaSyncMode.Free
      else -> AlphaSyncMode.Gps
    }
  val workMode = workMode ?: MessageRecvWorkModeConfig()
  enqueue(
    MessageAlpha(
      RecvPktType.RecvWorkModeConfig,
      workMode.copy(syncMode = syncMode),
    ),
  ).also {
    Napier.d("alpha, setSyncMode: $syncMode")
  }
}
