package com.wanontech.dimo.mock

import com.wanontech.dimo.module.gamma.DevState
import com.wanontech.dimo.module.gamma.GnbState
import com.wanontech.dimo.module.gamma.GnssSelect
import com.wanontech.dimo.module.gamma.SyncState
import com.wanontech.dimo.module.gamma.WorkMode
import com.wanontech.dimo.module.gamma.enb.HeartbeatMessage
import com.wanontech.dimo.module.gamma.enb.VersionResponse

fun HeartbeatMessage.Companion.mock(): HeartbeatMessage =
  HeartbeatMessage(
    gnbState0 = GnbState.RUNNING,
    gnbState1 = GnbState.SYNC,
    gpsSyncState = SyncState.SYNCED,
    timeSyncState = SyncState.SYNCED,
    airSyncState = SyncState.PARTIAL,
    wifiIp = "192.168.1.1",
    wifiSsid = "TestSSID",
    devId = "DUMMY-DEVICE-ID-001",
    btName = "DemoBT",
    voltage = listOf(3700, 3650, 3600, 3550),
    temperature = listOf(42, 43, 41, 40),
    workMode = WorkMode.CONTROL,
    devState = DevState.NORMAL,
    devName = "GammaBoard",
    longitude = 120123456,
    latitude = 30123456,
    dualCell = 1,
    gnssSelect = GnssSelect.MIXED,
    sysKickOff = 0,
    fanSpeed = 2500,
    gnbExtState = 0,
    extAsyncState = 1,
    dualStack = 1,
  )

fun VersionResponse.Companion.mock() =
  VersionResponse(
    hwVer = "HW_V1.2",
    logicVer = "LOGIC_V3.0",
    swVer = "SW_V5.6",
    boardSn = "SNMOCK12345678",
  )
