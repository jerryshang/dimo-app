package com.wanontech.dimo.ui.map

import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.maps.AMap
import com.amap.api.maps.AMapOptions
import com.amap.api.maps.MapView
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.Polygon
import com.amap.api.maps.model.PolygonOptions
import com.amap.api.maps.model.Polyline
import com.amap.api.maps.model.PolylineOptions
import com.amap.api.maps.model.Text
import com.amap.api.maps.model.TextOptions
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.geo.GridType
import com.wanontech.dimo.ui.theme.colorMapLine
import com.wanontech.dimo.ui.theme.colorMapText
import com.wanontech.dimo.ui.theme.colorMapTextBackground
import com.wanontech.dimo.ui.theme.colorMapTileBackground
import com.wanontech.dimo.ui.theme.colorMapTileBorder
import com.wanontech.dimo.ui.toAlpha
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummyOlcString8
import com.wanontech.helper.dummySsi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import kotlin.math.roundToInt

typealias Viz = Triple<String, Map<String, List<AreaSummary>>, GridMode>
typealias Movement = Pair<Location, Location>

actual class MapViewModel actual constructor(
  actual val db: Database,
  actual val prefsStream: StateFlow<UserPreferences>,
  actual val missionStream: StateFlow<Mission>,
  actual val focusedEinStream: StateFlow<String>,
  actual val locationStream: StateFlow<Location>,
  actual val terminalLocationStream: MutableStateFlow<Location>,
  actual val vm: AppViewModel,
) : ViewModel() {
//  val gridModeStream = MutableStateFlow(GridMode.Unspecified)
  val gridModeStream = vm.gridModeStream

  fun updateTerminalLocation(location: Location) = viewModelScope.launch { terminalLocationStream.emit(location) }

  val amap = mutableStateOf(null as AMap?)

  val terminalMarker = MutableStateFlow(null as Marker?)

  val vehicleMarker = MutableStateFlow(null as Marker?)
  val traceLines = MutableStateFlow<List<Polyline>>(listOf())

  private val summaryQueryMapper = { ein: String, olc: String?, ssi: Double? ->
    Pair(
      ein,
      AreaSummary(
        olc = olc ?: dummyOlcString10,
        ein = ein,
        ssi = ssi?.toFloat() ?: dummySsi,
        total = -1,
      ),
    )
  }

  private val polygonStream =
    vm.tileStateManager.tilesFlow
      .map { tiles ->
        val summaries: List<AreaSummary> =
          tiles[GridType.Hexagon]?.map { tileSummary ->
            AreaSummary(
              olc = tileSummary.tile.center.toString(),
              ein = focusedEinStream.value,
              ssi = tileSummary.ssi,
              total = -1,
            )
          } ?: emptyList()
        focusedEinStream.value to summaries
      }

  private val squareStream =
    vm.tileStateManager.tilesFlow
      .map { tiles ->
        val summaries: List<AreaSummary> =
          tiles[GridType.Square]?.map { tileSummary ->
            AreaSummary(
              olc = tileSummary.tile.center.toString(),
              ein = focusedEinStream.value,
              ssi = tileSummary.ssi,
              total = -1,
            )
          } ?: emptyList()
        focusedEinStream.value to summaries
      }

  @OptIn(ExperimentalCoroutinesApi::class)
  val activeSummariesStream: Flow<Map<String, List<AreaSummary>>> =
    prefsStream.mapLatest { it.map.gridType }.flatMapLatest { gridType ->
      missionStream.flatMapLatest { mission ->
//        when (gridType) {
//          GridType.Square ->
//            db.metricQueries
//              .summarizeActiveDetectionsByMission(
//                mission.id.toString(),
//                summaryQueryMapper,
//              ).asFlow()
//              .mapToList(Dispatchers.IO)
//              .map { list ->
//                Napier.d("list: $list")
//                list.groupBy({ it.first }) { it.second }
//              }

//          GridType.Hexagon ->
        vm.tileStateManager.tilesFlow
          .map { tiles ->
            val summaries: List<AreaSummary> =
              tiles[gridType]?.map { tileSummary ->
                AreaSummary(
                  olc = tileSummary.tile.center.toString(),
                  ein = focusedEinStream.value,
                  ssi = tileSummary.ssi,
                  total = -1,
                )
              } ?: emptyList()
            focusedEinStream.value to summaries
          }.scan(emptyMap()) { acc, (key, list) ->
            acc + (key to list)
          }

//          else -> TODO()
//        }
      }
    }

  private val summaryPolygonsStream = MutableStateFlow<Map<Pair<String, String>, Polygon>>(mapOf())
  private val summaryTextsStream = MutableStateFlow<Map<Pair<String, String>, Text>>(mapOf())

  private var mapView: WeakReference<MapView>? = null

  fun mapView(
    context: Context,
    savedInstanceState: Bundle?,
  ): MapView {
    var current = mapView?.get()
    if (current == null) {
      current = createMapView(context, savedInstanceState)
      mapView = WeakReference(current)
    }
    return current
  }

  private fun createMapView(
    context: Context,
    savedInstanceState: Bundle?,
  ): MapView =
    MapView(
      context,
      AMapOptions().apply {
        val mapOptions = prefsStream.value.map
        camera(
          CameraPosition(mapOptions.lastLocation.toLatLng().asGcj02(), mapOptions.zoom, 0f, 0f),
        )

        scaleControlsEnabled(true)
        zoomControlsEnabled(false)
        compassEnabled(true)
      },
    ).apply {
      onCreate(savedInstanceState)
//      onSaveInstanceState(savedInstanceState)
      if (amap.value == null) {
        amap.value =
          map.apply {
            mapType = prefsStream.value.map.type.code
            showMapText(true)
          }
      }
    }

  private var last: Location = Location.None
  val movementStream: StateFlow<Movement> =
    locationStream
      .map { curr ->
        if (haversine(last, curr) > 1.0) {
          Movement(last, curr)
        } else {
          Movement(Location.None, Location.None)
        }.also { last = curr }
      }.filter { it != Movement(Location.None, Location.None) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = Movement(Location.None, Location.None),
      )

  init {
    // tiles
    viewModelScope.launch(Dispatchers.Main) {
      combine(
        focusedEinStream,
        activeSummariesStream,
        gridModeStream,
      ) { ein, summaries, viewMode ->
        Viz(
          ein,
          when (viewMode) {
            GridMode.Probability -> summaries.mapValues { it.value.predictions() }
            GridMode.Strength -> summaries
            GridMode.Unspecified -> mapOf()
          },
          viewMode,
        )
      }.scan(
        Viz(dummyEin, mapOf(), GridMode.Unspecified),
      ) { previous, current ->
        val previousEin = previous.first
        val previousSummaries = previous.second

        val currentEin = current.first
        val currentSummaries = current.second

        val summaryPolygons = summaryPolygonsStream.value
        val summaryTexts = summaryTextsStream.value

        val currentViewMode = current.third

        amap.value?.run {
          val prev =
            (previousSummaries[previousEin] ?: listOf())
              .associateBy { Pair(it.olc, it.ein) }
              .filterNot { it.key.first.startsWith(dummyOlcString8) }
          val curr =
            (currentSummaries[currentEin] ?: listOf())
              .associateBy { Pair(it.olc, it.ein) }
              .filterNot { it.key.first.startsWith(dummyOlcString8) }

          val keysToUpdate = prev.keys intersect curr.keys
          val keysToCreate = curr.keys - prev.keys
          val keysToRemove = prev.keys - curr.keys

          // added
          val polygonsCreated =
            (keysToCreate + (keysToUpdate.filterNot { it in summaryPolygons.keys }))
              .mapNotNull { curr[it] }
              .map {
                val polygonEdges =
//                  if (prefsStream.value.map.gridType == GridType.Square) {
//                    it.olc.toLatLngs().map(LatLng::asGcj02)
//                  } else {
                  vm.tileStateManager.tilesFlow.value[prefsStream.value.map.gridType]
                    ?.first { item -> it.olc == item.tile.center.toString() }
                    ?.tile
                    ?.vertices
                    ?.map { LatLng(it.latitude.toDouble(), it.longitude.toDouble()).asGcj02() }
//                  }
//                Napier.d("type: ${prefsStream.value.map.gridType}, polygonEdges: $polygonEdges")
                Pair(it.olc, it.ein) to
                  addPolygon(
                    PolygonOptions()
                      .strokeWidth(2.0f)
                      .strokeColor(colorMapTileBorder.toArgb())
                      .fillColor(
                        colorMapTileBackground
                          .copy(
                            alpha =
                              (
                                if (currentViewMode == GridMode.Probability) {
                                  it.p * 100.0f
                                } else {
                                  it.ssi
                                }
                              ).toAlpha(),
                          ).toArgb(),
                      ).addAll(polygonEdges),
                  )
              }
          val textsCreated =
            (keysToCreate + (keysToUpdate.filterNot { it in summaryTexts.keys }))
              .mapNotNull { curr[it] }
              .map {
                val textPosition =
//                  if (prefsStream.value.map.gridType == GridType.Square) {
//                    it.olc.toLatLng().asGcj02()
//                  } else {
                  vm.tileStateManager.tilesFlow.value[prefsStream.value.map.gridType]
                    ?.first { item -> it.olc == item.tile.center.toString() }
                    ?.tile
                    ?.center
                    ?.let { LatLng(it.latitude.toDouble(), it.longitude.toDouble()).asGcj02() }
//                  }
                Pair(it.olc, it.ein) to
                  addText(
                    TextOptions()
                      .text(
                        (
                          if (currentViewMode ==
                            GridMode.Probability
                          ) {
                            (it.p * 100).roundToInt()
                          } else {
                            (it.ssi * prefsStream.value.board.ssiScale.max).roundToInt()
                          }
                        ).toString(),
                      ).fontSize(32)
                      .fontColor(colorMapText.toArgb())
                      .backgroundColor(colorMapTextBackground.toArgb())
                      .position(textPosition),
                  )
              }

          // updated
          val polygonsUpdated =
            keysToUpdate
              .filter { it in summaryPolygons.keys }
              .mapNotNull { curr[it] }
              .map {
                Pair(it.olc, it.ein) to
                  summaryPolygons[Pair(it.olc, it.ein)]!!.apply {
                    fillColor =
                      colorMapTileBackground
                        .copy(
                          alpha =
                            (
                              if (currentViewMode == GridMode.Probability) {
                                it.p * 100.0f
                              } else {
                                it.ssi * prefsStream.value.board.ssiScale.max
                              }
                            ).toAlpha(),
                        ).toArgb()
                  }
              }
          val textsUpdated =
            keysToUpdate
              .filter { it in summaryTexts.keys }
              .mapNotNull { curr[it] }
              .map {
                Pair(it.olc, it.ein) to
                  summaryTexts[Pair(it.olc, it.ein)]!!.apply {
                    text =
                      (
                        if (currentViewMode ==
                          GridMode.Probability
                        ) {
                          (it.p * 100).roundToInt()
                        } else {
                          (it.ssi * prefsStream.value.board.ssiScale.max).roundToInt()
                        }
                      ).toString()
                  }
              }

          // removed
          if (keysToRemove.isNotEmpty()) {
            keysToRemove.forEach { key ->
              summaryPolygons[key]?.remove()
              summaryTexts[key]?.remove()
            }
          }

          summaryPolygonsStream.emit(polygonsUpdated.toMap() + polygonsCreated - keysToRemove)
          summaryTextsStream.emit(textsUpdated.toMap() + textsCreated - keysToRemove)
        }

        current
      }.collect()
    }

    // lines
    // fixme if there are two of launch, the two will both not work....
    if (false) {
      viewModelScope.launch {
        movementStream.collect { movement ->
          amap.value?.run {
            if (movement.second != Location.None) {
              if (movement.first != Location.None) {
                traceLines.emit(
                  traceLines.value +
                    addPolyline(
                      PolylineOptions()
                        .color(colorMapLine.toArgb())
                        .zIndex(-1.0f)
                        .add(movement.first.toLatLng().asGcj02())
                        .add(movement.second.toLatLng().asGcj02()),
                    ),
                )
              }
            } else {
              traceLines.value.forEach { it.remove() }
              traceLines.emit(listOf())
            }
          }
        }
      }
    }
  }
}
