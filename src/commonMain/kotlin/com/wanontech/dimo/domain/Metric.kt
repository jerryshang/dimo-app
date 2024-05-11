package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid
import com.wanontech.helper.UUID_ZERO
import kotlinx.datetime.Instant
import java.util.UUID

data class Metric(
  val id: Uuid,
  val missionId: Uuid = UUID.fromString("00000000-0000-0000-0000-000000000000"),
  val t: Instant,
  val latitude: Float = Float.NaN,
  val longitude: Float = Float.NaN,
  val altitude: Float = Float.NaN,
  val olc: String = "22222222+22",
  val ein: String = "000000000000000",
  val si: Int = -1,
  val vehicleExt: String? = null,
  val deviceExt: String? = null,
  val moduleExt: String? = null,
) {
  companion object {
    val None = Metric(id = UUID_ZERO, t = Instant.DISTANT_PAST)
  }
}
