package com.wanontech.dimo.mock

import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.gamma.AirSyncState
import com.wanontech.dimo.board.gamma.CellState
import com.wanontech.dimo.board.gamma.DualCell
import com.wanontech.dimo.board.gamma.DualStack
import com.wanontech.dimo.board.gamma.GnbState
import com.wanontech.dimo.board.gamma.GnssSelect
import com.wanontech.dimo.board.gamma.GpsSyncState
import com.wanontech.dimo.board.gamma.PaState
import com.wanontech.dimo.board.gamma.SysKickoff
import com.wanontech.dimo.board.gamma.TimeSyncState
import com.wanontech.dimo.board.gamma.UeId
import com.wanontech.dimo.board.gamma.WorkMode
import com.wanontech.dimo.board.gamma.brd.GetCellCfgSimpleAck
import com.wanontech.dimo.board.gamma.brd.HeartbeatMessage
import com.wanontech.dimo.board.gamma.brd.QueryVersionAck
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoLteMessage
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoMessage
import kotlin.random.Random

val gnbStates = listOf(GnbState.Idle, GnbState.Tracing, GnbState.Configuring)

fun HeartbeatMessage.Companion.mock(paState: PaState): HeartbeatMessage =
  HeartbeatMessage(
    cellStates =
      listOf(
        CellState(
          0,
          if (paState == PaState.Standby) GnbState.Idle else gnbStates.random(),
          if (paState == PaState.Standby) AirSyncState.Idle else AirSyncState.Success,
        ),
        CellState(
          1,
          if (paState == PaState.Standby) GnbState.Idle else gnbStates.random(),
          if (paState == PaState.Standby) AirSyncState.Idle else AirSyncState.Success,
        ),
        CellState(
          2,
          if (paState == PaState.Standby) GnbState.Idle else gnbStates.random(),
          if (paState == PaState.Standby) AirSyncState.Idle else AirSyncState.Success,
        ),
        CellState(
          3,
          if (paState == PaState.Standby) GnbState.Idle else gnbStates.random(),
          if (paState == PaState.Standby) AirSyncState.Idle else AirSyncState.Success,
        ),
      ),
    gpsSyncState = GpsSyncState.Synchronized,
    timeSyncState = TimeSyncState.Configured,
    wifiIp = "192.168.1.1",
    wifiSsid = "TestSSID",
    devId = "DUMMY-DEVICE-ID-001",
    btName = "DemoBT",
    voltage = listOf(Random.nextInt(30000, 37000), 0),
    temperature =
      listOf(
        Random.nextInt(40000, 50000),
        Random.nextInt(40000, 50000),
        Random.nextInt(40000, 50000),
      ),
    workMode = WorkMode.Catch,
    devState = 0,
    devName = "GammaBoard",
    longitude = 120123456,
    latitude = 30123456,
    dualCell = DualCell.Quad,
    gnssSelect = GnssSelect.Gps,
    sysKickOff = SysKickoff.Kickoff,
    fanSpeed = 2500,
    dualStack = DualStack.Dual,
  )

fun QueryVersionAck.Companion.mock() =
  QueryVersionAck(
    result = true,
    hwVer = "HW_V1.2",
    logicVer = "LOGIC_V3.0",
    swVer = "SW_V5.6",
    boardSn = "SNMOCK12345678",
  )

fun GetCellCfgSimpleAck.Companion.mock(cellId: Int) =
  GetCellCfgSimpleAck(
    cellId = cellId,
    generation = if (cellId == 0 || cellId == 2) Band.Generation.NR else Band.Generation.LTE,
    gnbState = GnbState.entries.random(),
    arfcnDl = 0,
    arfcnUl = 0,
    txAttenuation = 0,
    rxGain = 0,
  )

fun ReportUeInfoMessage.Companion.mock(subject: String = subjectEin) =
  ReportUeInfoMessage(
    cellId = (0..3).random(),
    ue =
      UeId(
        imsi = (eins + List(20) { subject }).random(),
        guti = "",
      ),
    rsrp = (4..88).random(),
    rssi = (4..88).random(),
    distance = 0,
    rnti = 0,
  )

fun ReportUeInfoLteMessage.Companion.mock(subject: String = subjectEin) =
  ReportUeInfoMessage(
    cellId = (0..3).random(),
    ue =
      UeId(
        imsi = (eins + List(20) { subject }).random(),
        guti = "",
      ),
    rsrp = (4..88).random(),
    rssi = (4..88).random(),
    distance = 0,
    rnti = 0,
  )

val eins =
  List(99) {
    "460" + listOf("00", "01", "11", "15").random() +
      Random
        .nextLong(0, 9_999_999_999)
        .toString()
        .padStart(10, '0')
  }

val subjectEin = "460005784602157"
