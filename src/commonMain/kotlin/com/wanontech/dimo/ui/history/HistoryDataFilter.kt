package com.wanontech.dimo.ui.history

import kotlinx.datetime.Instant

data class HistoryDataFilter(
  val missionIds: List<String>,
  val ein: String = "",
  val from: Instant = Instant.DISTANT_PAST,
  val until: Instant = Instant.DISTANT_FUTURE,
)
