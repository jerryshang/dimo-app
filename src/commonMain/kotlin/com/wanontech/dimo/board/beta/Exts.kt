package com.wanontech.dimo.board.beta

import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.SyncSource
import com.wanontech.dimo.board.beta.lmt.MessageRemModeCfg
import com.wanontech.dimo.board.beta.lmt.MessageSetAdminStateCfg
import com.wanontech.dimo.board.beta.SyncMode as BetaSyncMode

fun Board.BoardBeta.toggleRf(enqueue: (MessageContent) -> Unit) {
  enqueue(
    MessageSetAdminStateCfg(
      workAdminState =
        if (rfStatus != RfStatus.On) {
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
  mode: SyncSource,
  enqueue: (MessageContent) -> Unit,
) {
  val syncSource: BetaSyncMode =
    when (mode) {
      SyncSource.Gps -> BetaSyncMode.Gps
      SyncSource.Air -> BetaSyncMode.Air
      SyncSource.Free -> BetaSyncMode.Air
      else -> BetaSyncMode.Gps
    }
  enqueue(
    MessageRemModeCfg(syncSource),
  )
}
