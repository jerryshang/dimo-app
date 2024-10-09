package com.wanontech.dimo.board.beta

import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.SyncMode
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageRemModeCfg
import com.wanontech.dimo.module.beta.lmt.MessageSetAdminStateCfg
import com.wanontech.dimo.module.beta.SyncMode as BetaSyncMode

fun Board.BoardBeta.toggleRf(enqueue: (MessageContent) -> Unit) {
  enqueue(
    MessageSetAdminStateCfg(
      workAdminState =
        if (rfStatus == RfStatus.Off) {
          if (sysMode == SysMode.TDD) {
            MessageSetAdminStateCfg.WorkAdminState.ActivationAndSync
          } else {
            MessageSetAdminStateCfg.WorkAdminState.Activation
          }
        } else {
          MessageSetAdminStateCfg.WorkAdminState.Deactivation
        },
    ),
  )
}

fun Board.BoardBeta.setSyncMode(
  mode: SyncMode,
  enqueue: (MessageContent) -> Unit,
) {
  val syncMode: BetaSyncMode =
    when (mode) {
      SyncMode.Gps -> BetaSyncMode.Gps
      SyncMode.Air -> BetaSyncMode.Air
      SyncMode.Free -> BetaSyncMode.Air
      else -> BetaSyncMode.Gps
    }
  enqueue(
    MessageRemModeCfg(syncMode),
  )
}
