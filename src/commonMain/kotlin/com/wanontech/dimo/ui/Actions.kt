package com.wanontech.dimo.ui

import com.benasher44.uuid.Uuid
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Subject

data class Actions(
  val newMission: () -> Unit,
  val deleteMission: (Uuid) -> Unit,
  val fetchMissionMetrics: (Uuid) -> List<Metric>,
  val deactivateSubjects: () -> Unit,
  val deliverSubjects: (List<Subject>) -> Unit,
  val vacuumData: () -> Unit,
  val sendHex: (String) -> Unit,
  val saveMetric: (Metric) -> Unit,
)
