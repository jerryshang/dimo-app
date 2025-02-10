package com.wanontech.helper

import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn

class HexagonStateManager(
  private val metricDetectionFlow: Flow<Metric>,
  private val missionFlow: Flow<Mission>,
  private val hexagonSizeMeters: Double,
  private val scope: CoroutineScope,
) {
  private data class HexagonState(
    val mission: Mission? = null,
    val ein: String? = null,
    val baseHexagon: Hexagon? = null,
    val currentHexagons: List<Hexagon> = emptyList(),
  )

  val hexagonsFlow: StateFlow<List<Hexagon>> =
    combine(
      metricDetectionFlow,
      missionFlow,
    ) { einLocation, mission ->
      Pair(einLocation, mission)
    }.scan<Pair<Metric, Mission>, HexagonState?>(null) { accumulator, (metric, mission) ->
      when {
        // Mission changed - reset state
        accumulator?.mission?.id != mission.id -> {
          HexagonState(mission = mission)
        }

        // Ein changed - reset state but keep mission
        accumulator.ein != metric.ein -> {
          HexagonState(
            mission = mission,
            ein = metric.ein,
          )
        }

        // First location for this ein/mission combination
        accumulator.baseHexagon == null -> {
          val firstHexagon =
            Hexagon.createCentered(metric.location, hexagonSizeMeters).copy(ssi = metric.ssi)
          HexagonState(
            mission = mission,
            ein = metric.ein,
            baseHexagon = firstHexagon,
            currentHexagons = listOf(firstHexagon),
          )
        }

        // Subsequent locations - align to base hexagon grid
        else -> {
          val newHexagon =
            HexGrid(accumulator.baseHexagon, hexagonSizeMeters)
              .findHexagon(
                metric.location,
              ).copy(ssi = metric.ssi)

          // Add new hexagon to the list if it's not already present
          val updatedHexagons = accumulator.currentHexagons.toMutableList()
          val found =
            updatedHexagons.indexOfFirst { existing ->
              Location.distanceInMeters(existing.center, newHexagon.center) < hexagonSizeMeters / 10
            }
          if (found == -1) {
            updatedHexagons.add(newHexagon)
          } else {
            updatedHexagons[found] =
              updatedHexagons[found].copy(ssi = (updatedHexagons[found].ssi + metric.ssi) / 2)
          }

          HexagonState(
            mission = mission,
            ein = metric.ein,
            baseHexagon = accumulator.baseHexagon,
            currentHexagons = updatedHexagons,
          )
        }
      }
    }.map { state ->
      state?.currentHexagons ?: emptyList()
    }.stateIn(
      scope = scope,
      started = SharingStarted.Eagerly,
      initialValue = emptyList(),
    )
}
