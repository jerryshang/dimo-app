package com.wanontech.dimo.board.gamma

import com.wanontech.dimo.board.FunctionMode
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.gamma.trm.CfgNbCmd
import com.wanontech.dimo.board.gamma.trm.CfgNbLteCmd
import com.wanontech.dimo.board.gamma.trm.SetGpioModeCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceLteCmd
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Subject

fun BoardGamma.toggleRf(
  enqueue: (MessageContent) -> Unit,
  board: BoardGamma,
  updateBoard: (BoardGamma) -> Unit,
  activeSubjects: List<Subject>,
) {
  if (rfStatus == RfStatus.On) {
    // 配置关闭 PA
    enqueue(SetGpioModeCmd.off)
    // 结束侦码/定位
    when (board.funcMode) {
      FunctionMode.Capture -> {
        enqueue(StopCatchCmd(cellId = 0, keepCfg = false))
        enqueue(StopCatchLteCmd(cellId = 1, keepCfg = false))
        enqueue(StopCatchCmd(cellId = 2, keepCfg = false))
        enqueue(StopCatchLteCmd(cellId = 3, keepCfg = false))
      }

      FunctionMode.Trace -> {
        enqueue(StopTraceCmd(cellId = 0))
        enqueue(StopTraceLteCmd(cellId = 1))
        enqueue(StopTraceCmd(cellId = 2))
        enqueue(StopTraceLteCmd(cellId = 3))
      }

      else -> {}
    }
    updateBoard(board.copy(rfStatus = RfStatus.Off, funcMode = FunctionMode.Unspecified))
  } else {
    // 开启功放为接收状态
    enqueue(SetGpioModeCmd.init)
    // 配置频点参数
    enqueue(
      CfgNbCmd.template.copy(
        cellId = 0,
        mnc = board.cellConfigs[0].mnc ?: 0,
        arfcnDl = board.cellConfigs[0].channels[0].arfcn,
      ),
    )
    enqueue(
      CfgNbLteCmd.template.copy(
        cellId = 1,
        mnc = board.cellConfigs[1].mnc ?: 0,
        arfcnDl = board.cellConfigs[1].channels[0].arfcn,
      ),
    )
    enqueue(
      CfgNbCmd.template.copy(
        cellId = 2,
        mnc = board.cellConfigs[0].mnc ?: 0,
        arfcnDl = board.cellConfigs[0].channels[0].arfcn,
      ),
    )
    enqueue(
      CfgNbLteCmd.template.copy(
        cellId = 3,
        mnc = board.cellConfigs[3].mnc ?: 0,
        arfcnDl = board.cellConfigs[3].channels[0].arfcn,
      ),
    )
    // 配置功率衰减
    // enqueue(SetTxPowerOffsetCmd(cellId = 0, arfcn = 0, txAtten = 0))

    if (activeSubjects.isNotEmpty()) {
      val ueIds = activeSubjects.map { UeId(imsi = it.ein, guti = "0") }
      // 各小区启动定位
      enqueue(StartTraceCmd(cellId = 0, ueIds = ueIds))
      enqueue(StartTraceLteCmd(cellId = 1, ueIds = ueIds))
      enqueue(StartTraceCmd(cellId = 2, ueIds = ueIds))
      enqueue(StartTraceLteCmd(cellId = 3, ueIds = ueIds))

      updateBoard(board.copy(rfStatus = RfStatus.On, funcMode = FunctionMode.Capture))
    } else {
      enqueue(StartCatchCmd.template.copy(cellId = 0))
      enqueue(StartCatchLteCmd.template.copy(cellId = 1))
      enqueue(StartCatchCmd.template.copy(cellId = 2))
      enqueue(StartCatchLteCmd.template.copy(cellId = 3))

      updateBoard(board.copy(rfStatus = RfStatus.On, funcMode = FunctionMode.Trace))
    }
    enqueue(SetGpioModeCmd.on)
  }
}
