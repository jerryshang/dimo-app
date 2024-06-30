package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummyUuid
import kotlinx.datetime.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class MetricWithTarget(
  @Contextual
  val id: Uuid,
  @Contextual
  val missionId: Uuid = dummyUuid,
  val t: Instant,
  val latitude: Float = Float.NaN,
  val longitude: Float = Float.NaN,
  val altitude: Float = Float.NaN,
  val olc: String = dummyOlcString10,
  val ein: String = dummyEin,
  val si: Int = -1,
  val vehicleExt: String? = null,
  val deviceExt: String? = null,
  val moduleExt: String? = null,
  val target: Target? = null,
) {
  companion object {
    val None = MetricWithTarget(id = dummyUuid, t = Instant.DISTANT_PAST)
  }
}
