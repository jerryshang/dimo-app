package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummySsi
import fmtHex
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class MetricPayload
  @OptIn(ExperimentalTime::class)
  constructor(
    @Contextual
    val id: Uuid,
    val deviceId: String,
    @Contextual
    val t: Instant,
    val latitude: Float,
    val longitude: Float,
    val altitude: Float? = Float.NaN,
    val ein: String? = null,
    val ssi: Int? = null,
    @Contextual
    val missionId: Uuid? = null,
    val module: ModuleExt? = null,
    val vehicle: VehicleExt? = null,
  ) {
    @OptIn(ExperimentalTime::class)
    override fun toString(): String =
      "${t.toLocalDateTime(TimeZone.currentSystemDefault()).time}: " +
        "($latitude N, $longitude E) $ein"

    @Serializable
    data class ModuleExt(
      val active: Boolean = true,
      val rfOn: Boolean = false,
      val arfcn: Int = -1,
    )

    @Serializable
    data class VehicleExt(
      val speed: Float = 0.0f,
    )
  }

@OptIn(ExperimentalTime::class)
fun Metric.toMetricPayload(): MetricPayload =
  MetricPayload(
    id = Uuid.parse(id.toString()),
    deviceId = deviceId.encodeToByteArray().fmtHex(separator = ""),
    t = t,
    latitude = latitude,
    longitude = longitude,
    altitude = altitude,
    ein = if (ein == dummyEin) null else ein,
    // ssi is normalized
    ssi = if (ssi == dummySsi) -1 else (ssi * 100).toInt(),
    missionId = Uuid.parse(missionId.toString()),
    // FIXME
    module =
      boardExt?.let {
        MetricPayload.ModuleExt(
          active = true,
          rfOn = true,
          arfcn = 0,
        )
      },
    // FIXME
    vehicle =
      vehicleExt?.let {
        MetricPayload.VehicleExt(
          speed = 0f,
        )
      },
  )
