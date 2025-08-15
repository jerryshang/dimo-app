package com.wanontech.dimo.cloud

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.SyncLog
import com.wanontech.dimo.ui.PushState
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import fmtHex
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
suspend fun handleUpload(
  deviceStream: StateFlow<Device>,
  prefsStream: StateFlow<UserPreferences>,
  db: Database,
  eventManager: EventManager,
  updatePushState: (PushState) -> Unit,
) = coroutineScope {
  var uploadJob: Job? = null

  prefsStream.mapLatest { it.cloudData }.collect { cloudPrefs ->
    Napier.v("prefs: $cloudPrefs")
    uploadJob?.cancel()
    uploadJob = null

    if (!cloudPrefs.enabled) return@collect

    val ed = cloudPrefs.endpoint.extractEndpointDetails()
    if (ed == null) {
      Napier.e("invalid endpoint: ${cloudPrefs.endpoint}")
      return@collect
    }
    val cloudService =
      when (ed.protocol) {
        "mqtt" -> {
          MqttCloudDataService(
            host = ed.domain,
            port = ed.port,
            // /drone/{device_id}/data/{data_type}/up
            // data_type = detection
            topic =
              ed.path.replace(
                "{device_id}",
                deviceStream.value.id
                  .encodeToByteArray()
                  .fmtHex(separator = ""),
              ),
            username = cloudPrefs.subject,
            password = cloudPrefs.credential,
          )
        }

        "http", "https" -> {
          HttpCloudDataService.instance(
            credential = cloudPrefs.credential,
            endpoint = cloudPrefs.endpoint,
          )
        }

        else -> {
          Napier.e("unsupported protocol: ${ed.protocol}")
          return@collect
        }
      }

    if (uploadJob == null) {
      val lastMetricIdStream =
        MutableStateFlow(
          db.metricQueries
            .selectLastMetric()
            .executeAsOneOrNull()
            ?.id ?: dummyUuid.toString(),
        )
      uploadJob =
        launch {
          lastMetricIdStream
            .flatMapLatest { lastId ->
              db.metricQueries
                .selectNewMetrics(lastId)
                .asFlow()
                .mapToList(Dispatchers.IO)
                .map { list -> list.map(Metric::from) }
            }.filter { it.isNotEmpty() }
            .collect { metrics ->
              launch(Dispatchers.IO) {
                cloudService.uploadMetrics(metrics) { id, ret ->
                  updateUploadResult(id, ret, updatePushState, db, eventManager)
                }
              }

              // update latest
              if (metrics.isNotEmpty()) {
                lastMetricIdStream.emit(metrics.maxOf { it.id.toString() })
              }
            }
        }
    }
  }
}

@OptIn(ExperimentalTime::class)
private fun updateUploadResult(
  metricId: Uuid,
  result: Boolean,
  updatePushState: (PushState) -> Unit,
  db: Database,
  eventManager: EventManager,
) {
  if (result) {
    updatePushState(PushState.Uploading(Clock.System.now()))
    db.syncLogQueries
      .upsert(
        id = id().toString(),
        metricId = metricId.toString(),
        dest = "cloud",
        state = SyncLog.SyncState.Done.toString(),
        t = Clock.System.now().toEpochMilliseconds(),
      )
//    eventManager.log("uploaded: $metricId")
  } else {
    updatePushState(PushState.Error())
    db.syncLogQueries
      .upsert(
        id = id().toString(),
        metricId = metricId.toString(),
        dest = "cloud",
        state = SyncLog.SyncState.Failed.toString(),
        t = Clock.System.now().toEpochMilliseconds(),
      )
//    eventManager.log("upload failed: $metricId")
  }
}
