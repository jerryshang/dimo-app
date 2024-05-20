package com.wanontech.dimo.ui

import com.wanontech.dimo.domain.Target

data class TargetCommands(
  val targets: List<Target>,
  val saveTarget: (Target) -> Unit,
  val deleteTarget: (Target) -> Unit,
  val deactivateTargets: () -> Unit,
)
