package com.wanontech.dimo.data

import com.wanontech.dimo.domain.Mission
import com.wanontech.helper.id
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.uuid.Uuid

suspend fun createMission(
  db: Database,
  missionStream: MutableStateFlow<Mission>,
): Uuid =
  coroutineScope {
    val mission = Mission(id())
    db.missionQueries.insert(mission.saveable())
    missionStream.emit(mission)
    mission.id
  }
