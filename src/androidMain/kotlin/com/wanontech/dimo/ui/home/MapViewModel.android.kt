package com.wanontech.dimo.ui.home

import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.amap.api.maps.AMap
import com.amap.api.maps.AMap.MAP_TYPE_SATELLITE
import com.amap.api.maps.AMapOptions
import com.amap.api.maps.MapView
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.Polygon
import com.amap.api.maps.model.PolygonOptions
import com.amap.api.maps.model.Polyline
import com.amap.api.maps.model.PolylineOptions
import com.amap.api.maps.model.Text
import com.amap.api.maps.model.TextOptions
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.ui.map.MapViewMode
import com.wanontech.dimo.ui.map.asGcj02
import com.wanontech.dimo.ui.map.defaultCameraPosition
import com.wanontech.dimo.ui.map.predictions
import com.wanontech.dimo.ui.map.toLatLng
import com.wanontech.dimo.ui.map.toLatLngs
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import kotlin.math.roundToInt

typealias Viz = Triple<String, Map<String, List<AreaSummary>>, MapViewMode>
typealias Movement = Pair<Location, Location>

actual class MapViewModel actual constructor(
  actual val db: Database,
  actual val prefsStream: StateFlow<UserPreferences>,
  actual val missionStream: StateFlow<Mission>,
  actual val focusedEinStream: StateFlow<String>,
  actual val locationStream: StateFlow<Location>,
) : ViewModel() {
  val mapViewModeStream = MutableStateFlow(MapViewMode.Unspecified)
  val amap = mutableStateOf(null as AMap?)

  val terminalMarker = MutableStateFlow(null as Marker?)

  val vehicleMarker = MutableStateFlow(null as Marker?)
  val traceLines = MutableStateFlow<List<Polyline>>(listOf())

  @OptIn(ExperimentalCoroutinesApi::class)
  val activeSummariesStream: Flow<Map<String, List<AreaSummary>>> =
    missionStream.flatMapLatest {
      db.metricQueries
        .summarizeActiveDetectionsByMission(it.id.toString()) { ein: String, olc: String?, ssi: Double? ->
          Pair(
            ein,
            AreaSummary(
              olc = olc ?: dummyOlcString10,
              ein = ein,
              ssi = ssi?.toFloat() ?: dummySsi,
              total = -1,
            ),
          )
        }.asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
          list.groupBy({ it.first }) { it.second }
        }
    }

  private val summaryPolygonsStream = MutableStateFlow<Map<Pair<String, String>, Polygon>>(mapOf())
  private val summaryTextsStream = MutableStateFlow<Map<Pair<String, String>, Text>>(mapOf())

  private var mapView: WeakReference<MapView>? = null

  fun mapView(
    context: Context,
    savedInstanceState: Bundle,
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
    savedInstanceState: Bundle,
  ): MapView =
    MapView(
      context,
      AMapOptions().apply {
        camera(defaultCameraPosition)
        scaleControlsEnabled(true)
        zoomControlsEnabled(false)
        compassEnabled(true)
      },
    ).apply {
      onCreate(savedInstanceState)
      onSaveInstanceState(savedInstanceState)
      if (amap.value == null) {
        amap.value =
          map.apply {
            mapType = MAP_TYPE_SATELLITE
            showMapText(true)
          }
      }
    }

  val movementStream: StateFlow<Movement> =
    locationStream
      .scan(Movement(Location.None, Location.None)) { prev, curr ->
        Movement(prev.second, curr)
      }.stateIn(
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
        mapViewModeStream,
      ) { ein, summaries, viewMode ->
        Viz(
          ein,
          when (viewMode) {
            MapViewMode.TileProbability -> summaries.mapValues { it.value.predictions() }
            MapViewMode.TileSignal -> summaries
            MapViewMode.Unspecified -> mapOf()
          },
          viewMode,
        )
      }.scan(
        Viz(dummyEin, mapOf(), MapViewMode.Unspecified),
      ) { previous, current ->
        val previousEin = previous.first
        val previousSummaries = previous.second

        val currentEin = current.first
        val currentSummaries = current.second

        val summaryPolygons = summaryPolygonsStream.value
        val summaryTexts = summaryTextsStream.value

        val currentViewMode = current.third

//        log(
//          "combined viz",
//          "viewMode: ${mapViewModeStream.value}, currentViewMode: $currentViewMode",
//        )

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

//          log("init", "viewMode: ${mapViewModeStream.value}")
//          log("init", "prev: ${prev.keys.joinToString()}, curr: ${curr.keys.joinToString()}")
//          log("init", "toUpdate: ${keysToUpdate.joinToString()}")
//          log("init", "toCreate: ${keysToCreate.joinToString()}")
//          log("init", "toRemove: ${keysToRemove.joinToString()}")

          // added
          val polygonsCreated =
            (keysToCreate + (keysToUpdate.filterNot { it in summaryPolygons.keys }))
              .mapNotNull { curr[it] }
              .map {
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
                                if (currentViewMode == MapViewMode.TileProbability) {
                                  it.p * 100.0f
                                } else {
                                  it.ssi
                                }
                              ).toAlpha(),
                          ).toArgb(),
                      ).addAll(it.olc.toLatLngs().map(LatLng::asGcj02)),
                  )
              }
          val textsCreated =
            (keysToCreate + (keysToUpdate.filterNot { it in summaryTexts.keys }))
              .mapNotNull { curr[it] }
              .map {
                Pair(it.olc, it.ein) to
                  addText(
                    TextOptions()
                      .text(
                        (
                          if (currentViewMode ==
                            MapViewMode.TileProbability
                          ) {
                            (it.p * 100).roundToInt()
                          } else {
                            (it.ssi / UserPreferences.SsiScale.BASE * prefsStream.value.module.ssiScale.max).roundToInt()
                          }
                        ).toString(),
                      ).fontSize(32)
                      .fontColor(colorMapText.toArgb())
                      .backgroundColor(colorMapTextBackground.toArgb())
                      .position(it.olc.toLatLng().asGcj02()),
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
                              if (currentViewMode == MapViewMode.TileProbability) {
                                it.p * 100.0f
                              } else {
                                it.ssi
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
                          MapViewMode.TileProbability
                        ) {
                          (it.p * 100).roundToInt()
                        } else {
                          (it.ssi / UserPreferences.SsiScale.BASE * prefsStream.value.module.ssiScale.max).roundToInt()
                        }
                      ).toString()
                  }
              }

          // removed
          if (keysToRemove.isNotEmpty()) {
            keysToRemove.forEach { key ->
              summaryPolygons[key]
                ?.remove()
//                ?.also { log("remove", "removed by $key") }
//                ?: log("remove", "cannot got by $key")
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
