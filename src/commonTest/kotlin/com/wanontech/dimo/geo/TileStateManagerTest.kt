package com.wanontech.dimo.geo

import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.helper.dummyDeviceId
import com.wanontech.helper.dummyUuid
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class)
class TileStateManagerTest {
  @OptIn(ExperimentalTime::class)
  @Test
  fun testTileCollectionSizeLimits() =
    runTest {
      // Create test data
      val testDispatcher = StandardTestDispatcher(testScheduler)
      val testScope = TestScope(testDispatcher)
      val metricFlow = MutableSharedFlow<Metric>()
      val missionFlow = MutableStateFlow(Mission(id = dummyUuid))

      // Create TileStateManager with a small maxTilesPerType limit for testing
      val maxTilesPerType = 5
      val tileStateManager =
        TileStateManager(
          metricFlow = metricFlow,
          missionFlow = missionFlow,
          sizeMeters = 100.0,
          scope = testScope,
          maxTilesPerType = maxTilesPerType,
        )

      // Collect the tiles flow in a separate coroutine
      val collectedTiles = mutableListOf<Map<GridType, List<TileSummary>>>()
      val collectJob =
        testScope.launch {
          tileStateManager.tilesFlow.collect { tiles ->
            collectedTiles.add(tiles)
          }
        }

      // Emit metrics with different locations to create more tiles than the limit
      val baseLatitude = 37.7749f
      val baseLongitude = -122.4194f

      // Emit initial metric to initialize the tile state
      metricFlow.emit(createMetric("test-ein", baseLatitude, baseLongitude))

      // Emit more metrics with locations far enough apart to create new tiles
      for (i in 1..10) {
        // Move location enough to create a new tile
        val latitude = baseLatitude + (i * 0.01f)
        val longitude = baseLongitude + (i * 0.01f)
        metricFlow.emit(createMetric("test-ein", latitude, longitude))
      }

      // Check that the number of tiles is limited to maxTilesPerType
      val hexagonTiles = collectedTiles.lastOrNull()?.get(GridType.Hexagon) ?: emptyList()
      val squareTiles = collectedTiles.lastOrNull()?.get(GridType.Square) ?: emptyList()

      assertTrue(
        hexagonTiles.size <= maxTilesPerType,
        "Hexagon tiles size (${hexagonTiles.size}) should be limited to $maxTilesPerType",
      )
      assertTrue(
        squareTiles.size <= maxTilesPerType,
        "Square tiles size (${squareTiles.size}) should be limited to $maxTilesPerType",
      )

      // Clean up
      collectJob.cancel()
    }

  @OptIn(ExperimentalTime::class)
  private fun createMetric(
    ein: String,
    latitude: Float,
    longitude: Float,
  ): Metric =
    Metric(
      id = dummyUuid,
      t = Clock.System.now(),
      ein = ein,
      latitude = latitude,
      longitude = longitude,
      altitude = 0f,
      ssi = 50f,
      deviceId = dummyDeviceId,
    )
}
