package com.wanontech.dimo.module.beta

import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg

fun updateBetaTargets(
  activeTargets: List<Target>,
  enqueue: (MessageContent) -> Unit,
) {
  val workMode = if (activeTargets.isEmpty()) WorkMode.RepeatedlyCapture else WorkMode.Tracking
  val imsi = if (activeTargets.isEmpty()) "" else activeTargets[0].ein

  enqueue(MessageMeasUeCfg(MeasUeCfg(imsi = imsi, workMode = workMode)))

  // TODO 0xF039
  val blacklist = activeTargets.map(Target::ein)
}
