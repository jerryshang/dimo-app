package com.wanontech.dimo.module.beta

import androidx.compose.ui.util.fastAny
import com.wanontech.dimo.Event.Type
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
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
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_start_polling
import com.wanontech.helper.dummySignalLevel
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
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.jetbrains.compose.resources.StringResource
import kotlin.math.min
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

const val LOSS_TIMEOUT = 5000
const val TIMEOUT_CHECK_INTERVAL = 130
const val POLLING_INTERVAL_SECS = 6
const val ACK_TIMEOUT = 100
const val SEND_DELAY = 50

const val LM_BETA_HELPER_POLLING = "bhlp. polling"

fun PollingState.next(status: PollingStatus) =
  this.copy(
    status = status,
    timeout =
      when (status) {
        PollingStatus.Off, PollingStatus.On -> Instant.DISTANT_FUTURE
        PollingStatus.Paused -> Clock.System.now().plus(LOSS_TIMEOUT.milliseconds)
      },
  )

fun updateBetaTargets(
  activeTargets: List<Target>,
  enqueue: (MessageContent) -> Unit,
) {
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
    delay(SEND_DELAY.milliseconds)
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
  updatePollingState: (PollingStatus) -> Unit,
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
  if (targetsStream.value.fastAny { it.active && it.ein == imsi }
//    pollingStateStream.value.status == PollingStatus.On
  ) {
    log(LM_BETA_PROC_PROCESS, "target matched, stop polling")
    updatePollingState(PollingStatus.Paused)

    // make sure the current arfcn is not changed by stopping job
    CoroutineScope(Dispatchers.Default).launch {
      delay(SEND_DELAY.milliseconds)
//      enqueue(MessageSysArfcnMod(betaModule.cellRtCfg))
      log(LM_BETA_PROC_PROCESS, "target matched, ensure cfg")
    }
//    if (prefsStream.value.experimental.enableEngineering) {
//      postEvent(Type.Info, "beta, $mode,  $imsi")
//    }
  }
}

suspend fun handlePolling(
  pollingStateStream: StateFlow<PollingState>,
  updatePollingState: (PollingStatus) -> Unit,
  prefsStream: StateFlow<UserPreferences>,
  moduleStream: StateFlow<Module>,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (
    type: Type,
    res: StringResource,
    params: Any,
  ) -> Unit,
) = coroutineScope {
  launch {
    tickerFlow(TIMEOUT_CHECK_INTERVAL.milliseconds).collect {
      pollingStateStream.value.let {
        if (it.status == PollingStatus.Paused && Clock.System.now() > it.timeout) {
          log(LM_BETA_HELPER_POLLING, "now: ${Clock.System.now()}, timeout: ${it.timeout}")
          log(LM_BETA_HELPER_POLLING, "timeout, resume polling")
          updatePollingState(PollingStatus.On)
        }
      }
    }
  }
  val earfcnsChangeStream =
    prefsStream.scan(
      Pair(
        mapOf<DuplexMode, List<SysArfcn>>(),
        mapOf<DuplexMode, List<SysArfcn>>(),
      ),
    ) { acc, curr ->
      Pair(acc.second, curr.module.earfcns)
    }

  var pollingJob: Job? = null
  pollingStateStream
    .combine(earfcnsChangeStream) { polling, earfcnsChange ->
      val duplexMode =
        (moduleStream.value as? Module.ModuleBeta)?.sysMode?.mode ?: DuplexMode.Unknown

      Triple(
        polling,
        earfcnsChange.first[duplexMode]?.filterNot { it.band == Band.Unspecified } ?: listOf(),
        earfcnsChange.second[duplexMode]?.filterNot { it.band == Band.Unspecified } ?: listOf(),
      ).also {
        log(LM_BETA_HELPER_POLLING, "arfcns of triple, for $duplexMode:")
        log(LM_BETA_HELPER_POLLING, "prev: ${it.second.joinToString { it.dlEarfcn.toString() }} ")
        log(LM_BETA_HELPER_POLLING, "curr: ${it.third.joinToString { it.dlEarfcn.toString() }}")
      }
    }.distinctUntilChanged()
    .collectLatest { (polling, prev, arfcns) ->
      log(LM_BETA_HELPER_POLLING, "arfcns: ${arfcns.size}")
      log(LM_BETA_HELPER_POLLING, "polling: ${polling.status.name}")
      if (moduleStream.value !is Module.ModuleBeta) return@collectLatest
      when (polling.status) {
        PollingStatus.On -> {
//          if (prev.same(arfcns)) {
//            log(LM_BETA_HELPER_POLLING, "arfcns not changed, ignore")
//            return@collectLatest
//          }
          pollingJob?.cancel()

          log(LM_BETA_HELPER_POLLING, "start new polling job")
          var idxArfcn = 0
          pollingJob =
            launch {
              postEvent(
                Type.Info,
                Res.string.event_start_polling,
                arfcns.joinToString(", ") { it.dlEarfcn.toString() },
              )
              tickerFlow(POLLING_INTERVAL_SECS.seconds).collect {
                if (arfcns.isNotEmpty()) {
                  val betaModule =
                    moduleStream.value as? Module.ModuleBeta ?: Module.ModuleBeta.None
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

                  log(LM_BETA_HELPER_POLLING, "set arfcn: ${arfcns[idxNow].dlEarfcn}")

                  updateModule(
                    betaModule.copy(
                      arfcnState =
                        betaModule.arfcnState.copy(
                          next = arfcns[idxNow].dlEarfcn,
                          timeout = Clock.System.now().plus(ACK_TIMEOUT.milliseconds),
                        ),
                    ),
                  )
                }
              }
            }
        }

        PollingStatus.Off, PollingStatus.Paused -> {
          pollingJob?.cancel()
        }
      }
    }
}

fun MessageMeasInfoRpt.calcSignal() =
  if (measureValue == Int.MIN_VALUE || measureValue < 0) {
    dummySignalLevel
  } else {
    (min((measureValue / header.mode.mode.maxSignal()), 1.0f) * 100).toInt()
  }

fun DuplexMode.maxSignal(): Float =
  when (this) {
    DuplexMode.TDD -> 255 * 0.4f
    DuplexMode.FDD -> 255 * 0.7f
    DuplexMode.Unknown -> 255 * 1.0f
  }

fun <T> List<T>?.same(
  another: List<T>?,
  vararg extractors: (T) -> Any,
): Boolean =
  another?.let {
    it.size == this?.size &&
      it.none { itemRight ->
        this.none { itemLeft ->
          extractors.all { extractor ->
            extractor(
              itemLeft,
            ) == extractor(itemRight)
          }
        }
      }
  } ?: this.isNullOrEmpty()
