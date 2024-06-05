package com.wanontech.dimo.module.beta

import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.beta.enb.MessageMeasInfoRpt
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.ClearType
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.Movement
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.UeProperty
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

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

fun MessageMeasInfoRpt.calcSignal() =
  if (measureValue == Int.MIN_VALUE || measureValue < 0) {
    -1
  } else {
    min((measureValue / 2.55 * 2).toInt(), 100)
  }
