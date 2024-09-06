package com.wanontech.dimo.module.alpha

import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara.ControlMode
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara.ControlRange
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvQueryVer
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
import com.wanontech.dimo.module.alpha.enb.MessageSendUeInfo
import com.wanontech.helper.dummySsi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val initMessages =
  listOf(
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvAuthStatus),
    ),
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvRfPara),
    ),
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
    ),
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvAlignGps),
    ),
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvGetPaLnaInfo),
    ),
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvPollBand),
    ),
    MessageAlpha(
      RecvPktType.RecvQueryVer,
      MessageRecvQueryVer(),
    ),
    MessageAlpha(
      RecvPktType.RecvNowPara,
      MessageRecvNowPara(nowType = RecvPktType.RecvAutoConfig),
    ),
    // FIXME: set sync mode should be user controlled
//        MessageAlpha(
//          RecvPktType.RecvWorkModeConfig,
//          MessageRecvWorkModeConfig(syncMode = SyncMode.Free),
//        ),
  )

fun queryAlphaParas(
  delay: Long = 0L,
  enqueue: (MessageContent) -> Unit,
) {
  CoroutineScope(Dispatchers.IO).launch {
    delay(delay)
    initMessages.forEach {
      delay(250)
      enqueue(it)
    }
  }
}

fun updateAlphaSubjects(
  activeSubjects: List<Subject>,
  funcPara: MessageRecvFunctionPara?,
  enqueue: (MessageContent) -> Unit,
) {
  val controlRange = if (activeSubjects.isEmpty()) ControlRange.All else ControlRange.Blacklist
  val controlMode = if (activeSubjects.isEmpty()) ControlMode.Repeatedly else ControlMode.Default
  val blacklist = activeSubjects.map(Subject::ein)

  funcPara?.let { para ->
    enqueue(
      MessageAlpha(
        RecvPktType.RecvFunctionPara,
        para.copy(
          controlRange = controlRange,
          controlMode = controlMode,
        ),
      ),
    )
    enqueue(
      MessageAlpha(
        RecvPktType.RecvNowPara,
        MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
      ),
    )
  }
  enqueue(
    MessageAlpha(
      RecvPktType.RecvUpdateImsiLib,
      MessageRecvUpdateImsiLib(blacklist),
    ),
  )
}

fun MessageSendUeInfo.ssi(
  cfg: UserPreferences.Module,
  moduleType: ModuleType,
): Float =
  (if (cfg.alpha.ssiSource == UserPreferences.SsiSource.Dl) ssiDl() else ssiUl())
    .div(
      when (moduleType) {
        ModuleType.TDD -> cfg.alpha.ssiTdd
        ModuleType.FDD -> cfg.alpha.ssiFdd
        else -> DEF_ALPHA_SSI_MAX
      },
    ).let { if (it.isNaN()) dummySsi else it }

fun MessageSendUeInfo.ssiDl(): Float =
  ueDlPwr
    .slice(0 until ueDlPwrNo)
    .average()
    .toFloat()
    .let { if (it.isNaN()) dummySsi else it }

fun MessageSendUeInfo.ssiUl(): Float =
  ueUlPwr
    .slice(0 until ueUlPwrNo)
    .average()
    .toFloat()
    .let { if (it.isNaN()) dummySsi else it }
