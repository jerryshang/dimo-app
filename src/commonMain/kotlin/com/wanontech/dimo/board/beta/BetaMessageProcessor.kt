package com.wanontech.dimo.board.beta

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.Event
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.Obstruction
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.ArfcnState
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.jsonSerde
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.beta.CellState
import com.wanontech.dimo.module.beta.SysArfcn
import com.wanontech.dimo.module.beta.enb.MessageArfcnInd
import com.wanontech.dimo.module.beta.enb.MessageBaseInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCellStateInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCommonEnbAck
import com.wanontech.dimo.module.beta.enb.MessageControlUeListCfgAck
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.dimo.module.beta.enb.MessageMeasInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageMeasUeAck
import com.wanontech.dimo.module.beta.enb.MessageMeasUeCfgQueryAck
import com.wanontech.dimo.module.beta.enb.MessageMultiBandPowerDecreaseAck
import com.wanontech.dimo.module.beta.enb.MessageMultiBandPowerDecreaseQueryAck
import com.wanontech.dimo.module.beta.enb.MessageRebootAck
import com.wanontech.dimo.module.beta.enb.MessageRemInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageRemModeCfgAck
import com.wanontech.dimo.module.beta.enb.MessageSecondaryPlmnsQueryAck
import com.wanontech.dimo.module.beta.enb.MessageSecondaryPlmnsSetAck
import com.wanontech.dimo.module.beta.enb.MessageSelfCfgArfcnQueryAck
import com.wanontech.dimo.module.beta.enb.MessageSetAdminStateAck
import com.wanontech.dimo.module.beta.enb.MessageStateInd
import com.wanontech.dimo.module.beta.enb.MessageSyncInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageSysArfcnAck
import com.wanontech.dimo.module.beta.enb.MessageSysArfcnModAck
import com.wanontech.dimo.module.beta.enb.MessageSysInitSuccInd
import com.wanontech.dimo.module.beta.enb.MessageSysModeAck
import com.wanontech.dimo.module.beta.enb.MessageSysPwr1DecreaseAck
import com.wanontech.dimo.module.beta.enb.MessageUeInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageUnknown
import com.wanontech.dimo.module.beta.lmt.MessageGetArfcn
import com.wanontech.dimo.module.beta.lmt.MessageRebootCfg
import com.wanontech.dimo.module.beta.lmt.MessageSecondaryPlmnSet
import com.wanontech.dimo.module.beta.lmt.MessageSyncInfoQuery
import com.wanontech.dimo.module.beta.lmt.MessageSysInitSuccRsp
import com.wanontech.dimo.module.beta.plmn
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_failed
import com.wanontech.dimo.resources.enum_successful
import com.wanontech.dimo.resources.event_cfg_ctrl_ue_list
import com.wanontech.dimo.resources.event_fail_cfg_arfcn
import com.wanontech.dimo.resources.event_fail_cfg_meas
import com.wanontech.dimo.resources.event_fail_cfg_sys_mode
import com.wanontech.dimo.resources.event_fail_reboot
import com.wanontech.dimo.resources.event_fail_rem_mode
import com.wanontech.dimo.resources.event_fail_set_admin_state
import com.wanontech.dimo.resources.event_meas_cfg
import com.wanontech.dimo.resources.event_recv_cell_state
import com.wanontech.dimo.resources.event_result_multi_band_power_decrease
import com.wanontech.dimo.resources.event_result_secondary_plmns_set
import com.wanontech.dimo.resources.event_result_sys_arfcn_mod
import com.wanontech.dimo.resources.event_sent_query_cell_info
import com.wanontech.dimo.resources.event_sent_reboot
import com.wanontech.dimo.resources.event_sent_rem_mode
import com.wanontech.dimo.resources.event_sent_secondary_plmns_set
import com.wanontech.dimo.resources.event_sent_set_admin_state
import com.wanontech.dimo.resources.event_succ_cfg_arfcn
import com.wanontech.dimo.resources.event_succ_cfg_meas
import com.wanontech.dimo.resources.event_succ_cfg_sys_mode
import com.wanontech.dimo.resources.prompt_trigger_capturing
import com.wanontech.dimo.resources.prompt_trigger_detecting
import com.wanontech.dimo.ui.beta.stringRes
import com.wanontech.helper.dummySsi
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import org.jetbrains.compose.resources.StringResource
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.random.Random

const val LM_BETA_PROC_INIT = "bprc.    init"
const val LM_BETA_PROC_PROCESS = "bprc. process"

class BetaMessageProcessor(
  private val db: Database,
//  private val em: EventManager,
  private val prefs: StateFlow<UserPreferences>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val boardStream: MutableStateFlow<Board>,
  private val deviceStream: MutableStateFlow<Device>,
  private val missionStream: StateFlow<Mission>,
  private val subjectsStream: StateFlow<List<Subject>>,
  private val pollingStateStream: StateFlow<PollingState>,
  private val updatePollingState: (PollingState.PollingStatus) -> Unit,
  private val omStream: StateFlow<Obstruction>,
) : KoinComponent {
  private val eventManager by inject<EventManager>()

  init {
    CoroutineScope(Dispatchers.Default).launch {
      log(LM_BETA_PROC_INIT, "Handling board changing")
      boardStream
        .scan<Board, Board>(Board.BoardDummy) { previous, current ->
          if ((previous == Board.BoardBeta.None || previous == Board.BoardDummy || !previous.active) &&
            (current.type == MountableType.Beta && current.active)
          ) {
            current as Board.BoardBeta
            log(LM_BETA_PROC_INIT, "First connect, query cell info")
            eventManager.post(
              level = Event.Level.Debug,
              message = "Board is now active.",
              mode = Event.Mode.Silent,
            )

            eventManager.post(
              message = Res.string.event_sent_query_cell_info,
              mode = Event.Mode.Silent,
            )
            outStream.emit(MessageGetArfcn())
            moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.FirstQuerySent
            delay(50)
            outStream.emit(MessageSyncInfoQuery())

            delay(50)
            eventManager.post(
              level = Event.Level.Info,
              message = Res.string.event_sent_secondary_plmns_set,
              current.sysMode.plmn().second,
              mode = Event.Mode.Silent,
            )
            outStream.emit(MessageSecondaryPlmnSet(listOf(current.sysMode.plmn().second)))
          } else if (previous.active && !current.active) {
            eventManager.post(
              level = Level.Info,
              message = "Board is now inactive.",
              mode = Event.Mode.Silent,
            )
          }
          current
        }.collect {}
    }
  }

  suspend fun processBetaMessage(
    msg: MessageEnb,
    pack: MessagePack = MessagePack.BetaToTerminal,
  ) {
    if (omStream.value == Obstruction.Offline) {
      return
    }

    val currentBoard = boardStream.value as? Board.BoardBeta ?: Board.BoardBeta.None
    when (msg) {
      // periodic heartbeat
      is MessageSysInitSuccInd -> {
        val arfcn =
          SysArfcn(
            ulEarfcn = msg.ulEarfcn,
            dlEarfcn = msg.dlEarfcn,
            plmn = msg.plmn,
            band = msg.band,
          )

        log(LM_BETA_PROC_PROCESS, "hb, earfcn: ${msg.dlEarfcn}")
        boardStream.emit(
          currentBoard.copy(
            rfStatus =
              when (msg.cellState) {
                CellState.Idle -> RfStatus.Off
                CellState.Unknown -> RfStatus.Unknown
                else -> RfStatus.On
              },
            sysMode = msg.header.mode,
            cellState = msg.cellState,
            active = true,
            lastSeen = Clock.System.now(),
            syncMode = msg.syncMode,
            syncState = msg.syncState,
            cellRtCfg = arfcn,
            arfcnState = currentBoard.arfcnState.copy(current = msg.dlEarfcn),
          ),
        )

        outStream.emit(MessageSysInitSuccRsp(msg.header.mode))
      }

      // every reboot/power on of the cell
      is MessageStateInd -> {
        eventManager.post(
          level = if (msg.enbState.isFailed) Event.Level.Error else Event.Level.Info,
          message = Res.string.event_recv_cell_state,
          msg.enbState.stringRes(),
        )
      }

      is MessageRemInfoRpt -> {
      }

      // periodic report
      is MessageUeInfoRpt -> {
        if (omStream.value == Obstruction.Omit) {
          if (Random.nextInt(100) > 10) {
            return
          }
        }

        pausePolling(
          mode = FunctionMode.Capture,
          imsi = msg.imsi,
          pollingStream = pollingStateStream,
          updatePollingState = updatePollingState,
          subjectsStream = subjectsStream,
        )

        db.metricQueries.insert(
          Metric(
            id = id(),
            missionId = missionStream.value.id,
//            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            t = Clock.System.now(),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = msg.imsi,
            ssi = dummySsi,
            deviceId = deviceStream.value.id,
            boardExt =
              jsonSerde.encodeToString(
                ModuleExt(
                  type = MountableType.Beta,
                  earfcn = currentBoard.arfcnState.current,
                ),
              ),
          ).saveable(),
        )
      }

      // 0xf008
      is MessageMeasInfoRpt -> {
        if (omStream.value == Obstruction.Omit) {
          return
        }

        pausePolling(
          mode = FunctionMode.Detect,
          imsi = msg.imsi,
          pollingStream = pollingStateStream,
          updatePollingState = updatePollingState,
          subjectsStream = subjectsStream,
        )

        val ssi = msg.ssi(prefs.value.board)
        db.metricQueries.insert(
          Metric(
            id = id(),
            missionId = missionStream.value.id,
//            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            t = Clock.System.now(),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = msg.imsi,
            ssi = ssi,
            deviceId = deviceStream.value.id,
            boardExt =
              jsonSerde.encodeToString(
                ModuleExt(
                  type = MountableType.Beta,
                  earfcn = currentBoard.arfcnState.current,
                  ssi = msg.measureValue.toFloat(),
                ),
              ),
          ).saveable(),
        )
      }

      is MessageSysArfcnModAck -> {
        if (msg.result == 0) {
          eventManager.post(
            level = Event.Level.Info,
            message = Res.string.event_result_sys_arfcn_mod,
            currentBoard.arfcnState.next ?: -1,
            Res.string.enum_successful,
          )
          if (currentBoard.arfcnState.next != null &&
            ((currentBoard.arfcnState.timeout?.compareTo(Clock.System.now()) ?: 1) > 0)
          ) {
            boardStream.emit(
              currentBoard.copy(
                arfcnState = ArfcnState(current = currentBoard.arfcnState.next!!),
                lastSeen = Clock.System.now(),
              ),
            )
//            em.post(
//              type = Event.Type.Info,
//              "set current arfcn: ${board.arfcnState.band}, ${board.arfcnState.next}",
//            )
            log(
              LM_BETA_PROC_PROCESS,
              "set arfcn: ${currentBoard.arfcnState.band}, ${currentBoard.arfcnState.next}, done",
            )
          } else {
            boardStream.emit(currentBoard.copy(lastSeen = Clock.System.now()))
          }
        } else {
          eventManager.post(
            level = Event.Level.Error,
            message = Res.string.event_result_sys_arfcn_mod,
            currentBoard.arfcnState.next ?: -1,
            Res.string.enum_failed,
          )
          boardStream.emit(currentBoard.copy(lastSeen = Clock.System.now()))
        }
      }

      // 0xf004
      // ack for 0xf003
      is MessageSysArfcnAck -> {
        if (msg.result == 0) {
          eventManager.post(message = Res.string.event_succ_cfg_arfcn)
          if (currentBoard.arfcnState.next != null &&
            ((currentBoard.arfcnState.timeout?.compareTo(Clock.System.now()) ?: 1) > 0)
          ) {
            boardStream.emit(
              currentBoard.copy(
                arfcnState = ArfcnState(current = currentBoard.arfcnState.next!!),
                lastSeen = Clock.System.now(),
              ),
            )
            log(
              LM_BETA_PROC_PROCESS,
              "set arfcn: ${currentBoard.arfcnState.band}, ${currentBoard.arfcnState.next}, done",
            )
          } else {
            boardStream.emit(currentBoard.copy(lastSeen = Clock.System.now()))
          }
        } else {
          eventManager.post(level = Event.Level.Error, message = Res.string.event_fail_cfg_arfcn)
          boardStream.emit(currentBoard.copy(lastSeen = Clock.System.now()))
        }
      }

      // ack for config command
      is MessageSysModeAck -> {
        if (msg.result == 0) {
          eventManager.post(message = Res.string.event_succ_cfg_sys_mode)
          outStream.emit(MessageRebootCfg())
        } else {
          eventManager.post(level = Event.Level.Error, message = Res.string.event_fail_cfg_sys_mode)
        }
      }

      is MessageMeasUeAck -> {
        if (msg.result == 0) {
          eventManager.post(message = Res.string.event_succ_cfg_meas)
        } else {
          eventManager.post(level = Event.Level.Error, message = Res.string.event_fail_cfg_meas)
        }
      }

      is MessageSetAdminStateAck -> {
        if (msg.result == 0) {
          eventManager.post(message = Res.string.event_sent_set_admin_state)
        } else {
          eventManager.post(
            level = Event.Level.Error,
            message = Res.string.event_fail_set_admin_state,
          )
        }
      }

      is MessageRebootAck -> {
        if (msg.result == 0) {
          eventManager.post(message = Res.string.event_sent_reboot)
          boardStream.emit(Board.BoardBeta.None)
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.FirstQuerySent
        } else {
          eventManager.post(level = Event.Level.Error, message = Res.string.event_fail_reboot)
        }
      }

      is MessageControlUeListCfgAck -> {
        eventManager.post(
          level = Event.Level.Info,
          message = Res.string.event_cfg_ctrl_ue_list,
          "${msg.result}",
        )
        log(LM_BETA_PROC_PROCESS, "MessageControlUeListCfgAck: $msg")
      }

      is MessageArfcnInd -> {
        boardStream.emit(currentBoard.copy(cellCfg = msg.cfgInfo, lastSeen = Clock.System.now()))
        if ((
            moduleSettingStates[ModuleSettingKey.BetaCellCfg] == ModuleSettingState.FirstQuerySent &&
              prefs.value.board.autoTargeting
          ) ||
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] == ModuleSettingState.Obsoleted
        ) {
          log(LM_BETA_PROC_PROCESS, "Apply settings from app: workmode and targets.")
          val activeSubjects = subjectsStream.value.filter { it.active }
          if (activeSubjects.isNotEmpty()) {
            eventManager.post(Event.Level.Info, Res.string.prompt_trigger_detecting)
          } else {
            eventManager.post(Event.Level.Info, Res.string.prompt_trigger_capturing)
          }
          updateBetaSubjects(activeSubjects) {
            CoroutineScope(Dispatchers.Default).launch {
              outStream.emit(it)
            }
          }
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.Ready
        }
      }

      is MessageSyncInfoQueryAck -> {
        boardStream.emit(currentBoard.copy(syncMode = msg.syncMode, syncState = msg.syncState))
      }

      is MessageRemModeCfgAck -> {
        if (msg.result == 0) {
          eventManager.post(message = Res.string.event_sent_rem_mode)
        } else {
          eventManager.post(level = Event.Level.Error, message = Res.string.event_fail_rem_mode)
        }
      }

      is MessageMeasUeCfgQueryAck -> {
        val cfg = msg.measUeCfg
        eventManager.post(
          level = Event.Level.Info,
          message = Res.string.event_meas_cfg,
          cfg.workMode.stringRes(),
          cfg.redirectSubMode,
          cfg.capturePeriod,
          cfg.imsi,
          cfg.measReportPeriod,
          cfg.schdUeMaxPowerTxFlag,
          cfg.schdUeMaxPowerValue,
//          cfg.schdUeU1FixedPrbSwitch,
          cfg.campOnAllowedFlag,
          cfg.srsSwitch,
//          cfg.controlSubMode,
        )
      }

      is MessageMultiBandPowerDecreaseQueryAck -> {
        log(LM_BETA_PROC_PROCESS, "power query: ${msg.bandPowerDecreases}")
        eventManager.post(Event.Level.Info, "Got multi band power decrease config.")
        boardStream.emit(currentBoard.copy(powerDecreases = msg.bandPowerDecreases))
      }

      is MessageMultiBandPowerDecreaseAck -> {
        if (msg.result == 0) {
          eventManager.post(
            level = Event.Level.Info,
            message = Res.string.event_result_multi_band_power_decrease,
            Res.string.enum_successful,
          )
        } else {
          eventManager.post(
            level = Event.Level.Error,
            message = Res.string.event_result_multi_band_power_decrease,
            Res.string.enum_failed,
          )
        }
      }

      is MessageSecondaryPlmnsSetAck -> {
        log(LM_BETA_PROC_PROCESS, "$msg")
        msg.result.postAckEvent(Res.string.event_result_secondary_plmns_set)
      }

      is MessageSecondaryPlmnsQueryAck -> {
        log(LM_BETA_PROC_PROCESS, "$msg")
        eventManager.post(Event.Level.Info, "secondary plmns: ${msg.plmns}")
      }

      is MessageSelfCfgArfcnQueryAck -> {
        log(LM_BETA_PROC_PROCESS, "$msg")
      }

      // ack for other query command
      is MessageBaseInfoQueryAck,
      is MessageCellStateInfoQueryAck,
      is MessageSysPwr1DecreaseAck,
      -> {
        log(LM_BETA_PROC_PROCESS, "unprocessed: $msg")
      }

      is MessageCommonEnbAck -> {
        log(LM_BETA_PROC_PROCESS, "common ack: $msg")
      }

      is MessageUnknown ->
        log(
          LM_BETA_PROC_PROCESS,
          "ignore beta message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, " +
            "with pack: ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else ""}",
        )
    }
  }

  private fun Int.postAckEvent(res: StringResource) {
    if (this == 0) {
      eventManager.post(
        level = Event.Level.Info,
        message = res,
        Res.string.enum_successful,
      )
    } else {
      eventManager.post(
        level = Event.Level.Error,
        message = res,
        Res.string.enum_failed,
      )
    }
  }
}
