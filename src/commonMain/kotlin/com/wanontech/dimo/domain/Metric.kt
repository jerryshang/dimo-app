package com.wanontech.dimo.domain

import com.wanontech.helper.dummyDeviceId
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummySsi
import com.wanontech.helper.dummyUuid
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class Metric
  @OptIn(ExperimentalTime::class)
  constructor(
    @Contextual
    val id: Uuid,
    val t: Instant,
    @Contextual
    val missionId: Uuid = dummyUuid,
    @Contextual
    val segmentId: Uuid = dummyUuid,
    val segmentState: SegmentState = SegmentState.StandBy,
    val latitude: Float = Float.NaN,
    val longitude: Float = Float.NaN,
    val altitude: Float = Float.NaN,
    val olc: String = dummyOlcString10,
    val ein: String = dummyEin,
    val ssi: Float,
    val deviceId: String,
    val vehicleExt: String? = null,
    val deviceExt: String? = null,
    val boardExt: String? = null,
    val subject: Subject? = null,
  ) {
    @OptIn(ExperimentalTime::class)
    val location: Location
      get() = Location(latitude, longitude, t, altitude)

    companion object {
      @OptIn(ExperimentalTime::class)
      val None = Metric(id = dummyUuid, t = Instant.DISTANT_PAST, ssi = dummySsi, deviceId = dummyDeviceId)
    }
  }
