package com.wanontech.dimo.ui

import com.benasher44.uuid.Uuid
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Target

data class Actions(
  val newMission: () -> Unit,
  val deleteMission: (Uuid) -> Unit,
  val fetchMissionMetrics: (Uuid) -> List<Metric>,
  val deactivateTargets: () -> Unit,
  val deliverTargets: (List<Target>) -> Unit,
)
