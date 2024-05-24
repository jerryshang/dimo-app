package com.wanontech.dimo.ui

import com.benasher44.uuid.Uuid
import com.wanontech.dimo.domain.Metric

data class MissionActions(
  val newMission: () -> Unit,
  val deleteMission: (Uuid) -> Unit,
  val metrics: (Uuid) -> List<Metric>,
)
