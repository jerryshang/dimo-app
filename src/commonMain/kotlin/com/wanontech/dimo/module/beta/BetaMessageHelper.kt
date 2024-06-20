package com.wanontech.dimo.module.beta

import androidx.compose.ui.util.fastAny
import com.wanontech.dimo.ARFCN_DURATION_SECS
import com.wanontech.dimo.Event
import com.wanontech.dimo.Event.Type
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.PollingState.PollingStatus
import com.wanontech.dimo.module.beta.enb.MessageMeasInfoRpt
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.ClearType
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.Movement
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.UeProperty
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnMod
import com.wanontech.helper.log
import com.wanontech.helper.tickerFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.math.min
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

const val POLLING_TIMEOUT_MS = 1024
const val LM_BETA_HELPER_POLLING = "bhlp. polling"

fun PollingState.next(status: PollingStatus) =
  this.copy(
    status = status,
    timeout =
      when (status) {
        PollingStatus.Off, PollingStatus.On -> Instant.DISTANT_FUTURE
        PollingStatus.Paused -> Clock.System.now().plus(POLLING_TIMEOUT_MS.milliseconds)
      },
  )

fun updateBetaTargets(
  activeTargets: List<Target>,
  enqueue: (MessageContent) -> Unit,
) {
//  log("BetaMessageHelper..updateBetaTargets", "$activeTargets")
  CoroutineScope(Dispatchers.Default).launch {
    enqueue(
      MessageMeasUeCfg(
        MeasUeCfg(
          imsi = if (activeTargets.isEmpty()) "" else activeTargets[0].ein,
          workMode = if (activeTargets.isEmpty()) WorkMode.RepeatedlyCapture else WorkMode.Tracking,
          measReportPeriod = MessageMeasUeCfg.ReportPeriod.Ms240,
        ),
      ),
    )
    delay(50)
    enqueue(
      MessageControlUeListCfg(
        controlMovement = if (activeTargets.isEmpty()) Movement.Delete else Movement.Add,
        controlUeProperty = UeProperty.Blacklist,
        controlUeIdentities = activeTargets.map(Target::ein),
        clearType = ClearType.Blacklist,
      ),
    )
  }
}

fun pausePolling(
  mode: FunctionMode,
  imsi: String,
  betaModule: Module.ModuleBeta,
  pollingStateStream: StateFlow<PollingState>,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  targetsStream: StateFlow<List<Target>>,
  prefsStream: StateFlow<UserPreferences>,
  enqueue: suspend (MessageContent) -> Unit,
  postEvent: (Type, String) -> Unit,
) {
  log(
    LM_BETA_PROC_PROCESS,
    "targets: ${targetsStream.value.filter { it.active }.joinToString { it.ein }}",
  )
  log(LM_BETA_PROC_PROCESS, "imsi: $imsi, mode: $mode")
  if (targetsStream.value.fastAny { it.active && it.ein == imsi } &&
    pollingStateStream.value.status == PollingState.PollingStatus.On
  ) {
    log(LM_BETA_PROC_PROCESS, "target matched, stop polling")
    updatePollingState(PollingState.PollingStatus.Paused)

    // make sure the current arfcn is not changed by stopping job
    CoroutineScope(Dispatchers.Default).launch {
      delay(100)
      enqueue(MessageSysArfcnMod(betaModule.cellRtCfg))
      log(LM_BETA_PROC_PROCESS, "target matched, ensure cfg")
    }
    if (prefsStream.value.experimental.enableEngineering) {
      postEvent(Event.Type.Info, "beta, $mode,  $imsi")
    }
  }
}

suspend fun handlePolling(
  pollingStateStream: StateFlow<PollingState>,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  prefsStream: StateFlow<UserPreferences>,
  moduleStream: StateFlow<Module>,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (Type, String) -> Unit,
) = coroutineScope {
  launch {
    tickerFlow(130.milliseconds).collect {
      pollingStateStream.value.let {
        if (it.status == PollingState.PollingStatus.Paused && Clock.System.now() > it.timeout) {
          log(LM_BETA_HELPER_POLLING, "now: ${Clock.System.now()}, timeout: ${it.timeout}")
          log(LM_BETA_HELPER_POLLING, "timeout, resume polling")
          updatePollingState(PollingState.PollingStatus.On)
        }
      }
    }
  }

  var pollingJob: Job? = null
  pollingStateStream
    .combine(prefsStream) { r, p -> Pair(r, p.module.arfcns) }
    .distinctUntilChanged()
    .collectLatest { (polling, allArfcns) ->
      if (moduleStream.value !is Module.ModuleBeta) return@collectLatest
      log(LM_BETA_HELPER_POLLING, "polling: ${polling.status.name}")
      when (polling.status) {
        PollingState.PollingStatus.On -> {
          pollingJob?.cancel()

          val arfcns = allArfcns.filter { it.band != Band.Unspecified }

          var idxArfcn: Int = 0
          pollingJob =
            launch {
              tickerFlow(ARFCN_DURATION_SECS.seconds).collect {
                if (arfcns.isNotEmpty()) {
                  val betaModule = moduleStream.value as Module.ModuleBeta
                  val idxNow = (idxArfcn++) % arfcns.size
                  enqueue(
                    MessageSysArfcnMod(
                      arfcns[idxNow].copy(
                        cellId =
                          betaModule.cellCfg?.cellId
                            ?: Random.nextInt(65536),
                        uePMax = betaModule.cellCfg?.uePMax ?: 23,
                      ),
                    ),
                  )
//                  postEvent(
//                    Type.Info,
//                    "Try setting arfcn to ${arfcns[idxNow].band} ${arfcns[idxNow].dlEarfcn}",
//                  )
                  log(LM_BETA_HELPER_POLLING, "set arfcn: ${arfcns[idxNow].dlEarfcn}")

                  updateModule(
                    betaModule.copy(
                      arfcnState =
                        betaModule.arfcnState.copy(
                          next = arfcns[idxNow].dlEarfcn,
                          timeout = Clock.System.now().plus(100.milliseconds),
                        ),
                    ),
                  )
                }
              }
            }
        }

        PollingState.PollingStatus.Off, PollingState.PollingStatus.Paused -> {
          pollingJob?.cancel()
        }
      }
    }
}

fun MessageMeasInfoRpt.calcSignal() =
  if (measureValue == Int.MIN_VALUE || measureValue < 0) {
    -1
  } else {
    min((measureValue / 2.55 * 2).toInt(), 100)
  }
