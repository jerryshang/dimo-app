package com.wanontech.dimo.module.beta

import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.beta.enb.MessageMeasInfoRpt
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.ClearType
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.Movement
import com.wanontech.dimo.module.beta.lmt.MessageControlUeListCfg.UeProperty
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import kotlin.math.min

fun updateBetaTargets(
  activeTargets: List<Target>,
  enqueue: (MessageContent) -> Unit,
) {
//  log("BetaMessageHelper..updateBetaTargets", "$activeTargets")
  enqueue(
    MessageControlUeListCfg(
      controlMovement = if (activeTargets.isEmpty()) Movement.Delete else Movement.Add,
      controlUeProperty = UeProperty.Blacklist,
      controlUeIdentities = activeTargets.map(Target::ein),
      clearType = ClearType.Blacklist,
    ),
  )
  enqueue(
    MessageMeasUeCfg(
      MeasUeCfg(
        imsi = if (activeTargets.isEmpty()) "" else activeTargets[0].ein,
        workMode = if (activeTargets.isEmpty()) WorkMode.RepeatedlyCapture else WorkMode.Tracking,
      ),
    ),
  )
}

fun MessageMeasInfoRpt.calcSignal() =
  if (measureValue == Int.MIN_VALUE || measureValue < 0) {
    -1
  } else {
    min((measureValue / 2.55 * 2).toInt(), 100)
  }
