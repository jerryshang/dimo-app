package com.wanontech.dimo.update

import kotlinx.serialization.Serializable

@Serializable
data class UpdateInfo(
  val product: String,
  val module: String,
  val versionName: String,
  val versionCode: Long,
  val customer: String,
  val buildType: String,
  val fileName: String,
  val sizeBytes: Long? = null,
  val lastModifiedEpochMillis: Long? = null,
  val downloadUrl: String,
)
