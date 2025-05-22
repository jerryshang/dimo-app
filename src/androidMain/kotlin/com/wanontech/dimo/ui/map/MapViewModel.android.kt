package com.wanontech.dimo.ui.map

import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.maps.AMap
import com.amap.api.maps.AMapOptions
import com.amap.api.maps.MapView
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.Polygon
import com.amap.api.maps.model.PolygonOptions
import com.amap.api.maps.model.Polyline
import com.amap.api.maps.model.Text
import com.amap.api.maps.model.TextOptions
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.ui.colorMapText
import com.wanontech.dimo.ui.colorMapTextBackground
import com.wanontech.dimo.ui.colorMapTileBackground
import com.wanontech.dimo.ui.colorMapTileBorder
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
  private val gridModeStream = vm.gridModeStream

  fun updateTerminalLocation(location: Location) = viewModelScope.launch { terminalLocationStream.emit(location) }

  val amap = mutableStateOf(null as AMap?)

  val terminalMarker = MutableStateFlow(null as Marker?)

  val vehicleMarker = MutableStateFlow(null as Marker?)

  val gridMarker = MutableStateFlow(null as Marker?)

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

  @OptIn(ExperimentalCoroutinesApi::class)
  val activeSummariesStream: Flow<Map<String, List<AreaSummary>>> =
    prefsStream.mapLatest { it.map.gridType }.flatMapLatest { gridType ->
      missionStream.flatMapLatest {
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
              .map { key ->
                val polygonEdges =
                  vm.tileStateManager.tilesFlow.value[prefsStream.value.map.gridType]
                    ?.first { item -> key.olc == item.tile.center.toString() }
                    ?.tile
                    ?.vertices
                    ?.map { LatLng(it.latitude.toDouble(), it.longitude.toDouble()).asGcj02() }
                val polygon =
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
                                  key.p * 100.0f
                                } else {
                                  key.ssi
                                }
                              ).toAlpha(),
                          ).toArgb(),
                      ).addAll(polygonEdges),
                  )
                Pair(key.olc, key.ein) to polygon
              }
          val textsCreated =
            (keysToCreate + (keysToUpdate.filterNot { it in summaryTexts.keys }))
              .mapNotNull { curr[it] }
              .map {
                val textPosition =
                  vm.tileStateManager.tilesFlow.value[prefsStream.value.map.gridType]
                    ?.first { item -> it.olc == item.tile.center.toString() }
                    ?.tile
                    ?.center
                    ?.let { LatLng(it.latitude.toDouble(), it.longitude.toDouble()).asGcj02() }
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

          val polygonsMap = polygonsUpdated.toMap() + polygonsCreated - keysToRemove
          summaryPolygonsStream.emit(polygonsMap)
          summaryTextsStream.emit(textsUpdated.toMap() + textsCreated - keysToRemove)

          setOnMapClickListener { latLng ->
            polygonsMap
              .filter { (key, polygon) ->
                isPointInPolygon(latLng, polygon.points)
              }.values
              .firstOrNull()
              ?.let {
                val center = centroid(it.points)
                val content =
                  "${"%.3f".format(center.longitude)}\n${"%.3f".format(center.latitude)}"
                showInfoWindow(center, content, this)
              } ?: let {
              val marker = gridMarker.value
              marker?.remove()
              viewModelScope.launch { gridMarker.emit(null) }
            }
          }
        }

        current
      }.collect()
    }
  }

  private fun showInfoWindow(
    position: LatLng,
    content: String,
    aMap: AMap,
  ) {
    val marker = gridMarker.value
    marker?.remove()

    val newMarker =
      aMap.addMarker(
        MarkerOptions()
          .position(position)
          .title("坐标")
          .snippet(content)
          .icon(BitmapDescriptorFactory.fromBitmap(createBitmap(1, 1))) // 透明图标
          .anchor(0.5f, 0.5f),
      )
    newMarker?.showInfoWindow()
    viewModelScope.launch { gridMarker.emit(newMarker) }
  }

  fun isPointInPolygon(
    point: LatLng,
    polygon: List<LatLng>,
  ): Boolean {
    var intersectCount = 0
    val size = polygon.size
    for (i in 0 until size) {
      val a = polygon[i]
      val j = (i + 1) % size
      val b = polygon[j]

      if (rayCrossesSegment(point, a, b)) {
        intersectCount++
      }
    }
    return intersectCount % 2 == 1
  }

  private fun rayCrossesSegment(
    point: LatLng,
    a: LatLng,
    b: LatLng,
  ): Boolean {
    val px = point.longitude
    val py = point.latitude
    var ax = a.longitude
    var ay = a.latitude
    var bx = b.longitude
    var by = b.latitude

    // 先保证 ay <= by
    if (ay > by) {
      val tempX = ax
      val tempY = ay
      ax = bx
      ay = by
      bx = tempX
      by = tempY
    }

    // 点在边界的 y 范围之外
    if (py == ay || py == by) {
      // 避免落在顶点上，微调一下
      val tiny = 0.00000001
      val adjustedLat = py + tiny
      return rayCrossesSegment(LatLng(adjustedLat, px), LatLng(ax, ay), LatLng(bx, by))
    }

    if (py < ay || py > by) return false
    if (px >= maxOf(ax, bx)) return false

    // 计算交点的横坐标
    val intersectX = (py - ay) * (bx - ax) / (by - ay + 0.0) + ax

    return px < intersectX
  }

  private fun centroid(points: List<LatLng>): LatLng {
    var latSum = 0.0
    var lngSum = 0.0

    for (point in points) {
      latSum += point.latitude
      lngSum += point.longitude
    }

    val size = points.size
    return LatLng(latSum / size, lngSum / size)
  }
}
