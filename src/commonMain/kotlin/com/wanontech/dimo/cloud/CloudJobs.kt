package com.wanontech.dimo.cloud

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.SyncLog
import com.wanontech.dimo.ui.PushState
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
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
import kotlinx.datetime.Clock
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalCoroutinesApi::class)
suspend fun handleUpload(
  prefsStream: StateFlow<UserPreferences>,
  db: Database,
  postEvent: (level: Level, res: StringResource, params: Array<Any>, detail: String?) -> Unit,
  updatePushState: (PushState) -> Unit,
) = coroutineScope {
  var uploadJob: Job? = null

  prefsStream.mapLatest { it.cloudData }.collect { cloudPrefs ->
    Napier.v("prefs: $cloudPrefs")
    uploadJob?.cancel()
    uploadJob = null

    if (!cloudPrefs.enabled) return@collect

    val cloudService =
      HttpCloudDataService.instance(
        credential = cloudPrefs.credential,
        endpoint = cloudPrefs.endpoint,
      )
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
                val resp = cloudService.uploadMetrics(metrics)
                if (resp) {
                  updatePushState(PushState.Uploading(Clock.System.now()))
                  db.syncLogQueries.transaction {
                    metrics.forEach {
                      db.syncLogQueries
                        .upsert(
                          id = id().toString(),
                          metricId = it.id.toString(),
                          dest = "cloud",
                          state = SyncLog.SyncState.Done.toString(),
                          t = Clock.System.now().toEpochMilliseconds(),
                        )
                    }
                  }
                } else {
                  updatePushState(PushState.Error())
                  db.syncLogQueries.transaction {
                    metrics.forEach {
                      db.syncLogQueries
                        .upsert(
                          id = id().toString(),
                          metricId = it.id.toString(),
                          dest = "cloud",
                          state = SyncLog.SyncState.Failed.toString(),
                          t = Clock.System.now().toEpochMilliseconds(),
                        )
                    }
                  }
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
