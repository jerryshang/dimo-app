package com.wanontech.dimo.board.alpha

import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.SyncSource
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

fun Board.BoardAlpha.setSyncSource(
  source: SyncSource,
  enqueue: (MessageContent) -> Unit,
) {
  val syncSource: AlphaSyncMode =
    when (source) {
      SyncSource.Gps -> AlphaSyncMode.Gps
      SyncSource.Air -> AlphaSyncMode.Sniffer
      SyncSource.Free -> AlphaSyncMode.Free
      else -> AlphaSyncMode.Gps
    }
  val workMode = workMode ?: MessageRecvWorkModeConfig()
  enqueue(
    MessageAlpha(
      RecvPktType.RecvWorkModeConfig,
      workMode.copy(syncMode = syncSource),
    ),
  ).also {
    Napier.d("alpha, setSyncMode: $syncSource")
  }
}
