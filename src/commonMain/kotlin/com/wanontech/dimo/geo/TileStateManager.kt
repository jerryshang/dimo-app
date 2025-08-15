package com.wanontech.dimo.geo

import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.helper.distanceInMeters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn

data class TileSummary(
  val tile: Tile,
  val ssi: Float,
  val total: Int? = -1,
)

class TileStateManager(
  private val metricFlow: Flow<Metric>,
  private val missionFlow: Flow<Mission>,
  private val sizeMeters: Double,
  private val scope: CoroutineScope,
  private val maxTilesPerType: Int = 100, // Maximum number of tiles to store per grid type
) {
  private data class TileState(
    val mission: Mission? = null,
    val ein: String? = null,
    val start: TileDef? = null,
    val hexagonTiles: List<TileSummary> = emptyList(),
    val squareTiles: List<TileSummary> = emptyList(),
  )

  val tilesFlow: StateFlow<Map<GridType, List<TileSummary>>> =
    combine(
      metricFlow,
      missionFlow,
    ) { einLocation, mission ->
      Pair(einLocation, mission)
    }.filter { (metric, _) -> metric.location.valid() }
      .scan<Pair<Metric, Mission>, TileState?>(null) { tileState, (metric, mission) ->
        when {
          // Mission changed - reset state
          tileState?.mission?.id != mission.id -> {
            TileState(mission = mission)
          }

          // Ein changed - reset state but keep mission
          tileState.ein != metric.ein -> {
            TileState(
              mission = mission,
              ein = metric.ein,
            )
          }

          // First location for this ein/mission combination
          tileState.start == null -> {
            TileState(
              mission = mission,
              ein = metric.ein,
              start = TileDef(metric.location, sizeMeters),
              hexagonTiles =
                listOf(
                  TileSummary(
                    Hexagon.pin(metric.location, sizeMeters),
                    ssi = metric.ssi,
                  ),
                ),
              squareTiles =
                listOf(
                  TileSummary(
                    Square.pin(metric.location, sizeMeters),
                    ssi = metric.ssi,
                  ),
                ),
            )
          }

          // Subsequent locations - align to base hexagon grid
          else -> {
            val newHexagon =
              Hexagon.pin(metric.location, tileState.start.size, tileState.start.center)

            // hexagon
            val updatedHexagons = tileState.hexagonTiles.toMutableList()
            val found =
              updatedHexagons.indexOfFirst { existing ->
                Location.distanceInMeters(existing.tile.center, newHexagon.center) < sizeMeters / 10
              }
            if (found == -1) {
              // Add new tile and enforce size limit
              updatedHexagons.add(TileSummary(newHexagon, ssi = metric.ssi))
              // If we exceed the maximum size, remove the oldest tiles
              if (updatedHexagons.size > maxTilesPerType) {
                // Keep the most recent tiles (those with higher indices)
                val tilesToKeep = updatedHexagons.takeLast(maxTilesPerType)
                updatedHexagons.clear()
                updatedHexagons.addAll(tilesToKeep)
              }
            } else {
              updatedHexagons[found] =
                updatedHexagons[found].copy(ssi = (updatedHexagons[found].ssi + metric.ssi) / 2)
            }

            // square
            val newSquare =
              Square.pin(metric.location, tileState.start.size, tileState.start.center)
            val squareTiles = tileState.squareTiles.toMutableList()
            val foundSquare =
              squareTiles.indexOfFirst { existing ->
                Location.distanceInMeters(existing.tile.center, newSquare.center) < sizeMeters / 10
              }
            if (foundSquare == -1) {
              // Add new tile and enforce size limit
              squareTiles.add(TileSummary(newSquare, ssi = metric.ssi))
              // If we exceed the maximum size, remove the oldest tiles
              if (squareTiles.size > maxTilesPerType) {
                // Keep the most recent tiles (those with higher indices)
                val tilesToKeep = squareTiles.takeLast(maxTilesPerType)
                squareTiles.clear()
                squareTiles.addAll(tilesToKeep)
              }
            } else {
              squareTiles[foundSquare] =
                squareTiles[foundSquare].copy(ssi = (squareTiles[foundSquare].ssi + metric.ssi) / 2)
            }

            TileState(
              mission = mission,
              ein = metric.ein,
              start = tileState.start,
              hexagonTiles = updatedHexagons,
              squareTiles = squareTiles,
            )
          }
        }
      }.map { state ->
        mapOf(
          GridType.Hexagon to (state?.hexagonTiles ?: emptyList()),
          GridType.Square to (state?.squareTiles ?: emptyList()),
        )
//      state?.hexagonTiles ?: emptyList()
      }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = mapOf(),
      )
}
