@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.mock

import com.wanontech.dimo.board.gamma.AirSyncState
import com.wanontech.dimo.board.gamma.CellState
import com.wanontech.dimo.board.gamma.DualCell
import com.wanontech.dimo.board.gamma.DualStack
import com.wanontech.dimo.board.gamma.GnbState
import com.wanontech.dimo.board.gamma.GnssSelect
import com.wanontech.dimo.board.gamma.GpsSyncState
import com.wanontech.dimo.board.gamma.SysKickoff
import com.wanontech.dimo.board.gamma.TimeSyncState
import com.wanontech.dimo.board.gamma.UeId
import com.wanontech.dimo.board.gamma.WorkMode
import com.wanontech.dimo.board.gamma.enb.HeartbeatMessage
import com.wanontech.dimo.board.gamma.enb.ReportUeInfoMessage
import com.wanontech.dimo.board.gamma.enb.VersionResponse

fun HeartbeatMessage.Companion.mock(): HeartbeatMessage =
  HeartbeatMessage(
    cellStates =
      listOf(
        CellState(0, GnbState.entries.random(), AirSyncState.Success),
        CellState(1, GnbState.entries.random(), AirSyncState.Success),
        CellState(2, GnbState.entries.random(), AirSyncState.Success),
        CellState(3, GnbState.entries.random(), AirSyncState.Idle),
      ),
    gpsSyncState = GpsSyncState.Synchronized,
    timeSyncState = TimeSyncState.Configured,
    wifiIp = "192.168.1.1",
    wifiSsid = "TestSSID",
    devId = "DUMMY-DEVICE-ID-001",
    btName = "DemoBT",
    voltage = listOf(3700, 3650),
    temperature = listOf(42, 43, 41),
    workMode = WorkMode.Capture,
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

fun VersionResponse.Companion.mock() =
  VersionResponse(
    hwVer = "HW_V1.2",
    logicVer = "LOGIC_V3.0",
    swVer = "SW_V5.6",
    boardSn = "SNMOCK12345678",
  )

fun ReportUeInfoMessage.Companion.mock() =
  ReportUeInfoMessage(
    cellId = (0..3).random(),
    ue =
      UeId(
        imsi = "460005784602157",
        guti = "",
      ),
    rsrp = (4..88).random(),
    rssi = (4..88).random(),
    distance = 0,
    rnti = 0,
  )
