@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.cloud

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.Event.Type
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.SyncLog
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import com.wanontech.helper.log
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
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
import kotlinx.datetime.Clock.System.now

@Suppress("ktlint:standard:property-naming")
const val defaultCloudApi = "https://dimo.sniffly.cn/api"

// inited in server/src/main/resources/db/migration/V24.6.0__authn_tables.sql
@Suppress("ktlint:standard:property-naming")
const val defaultCloudToken = "tFklHeiEpJLN4Aob"

@OptIn(ExperimentalCoroutinesApi::class)
suspend fun handleUpload(
  prefsStream: StateFlow<UserPreferences>,
  db: Database,
  postEvent: (Type, String) -> Unit,
) = coroutineScope {
  var uploadJob: Job? = null

  prefsStream.mapLatest { it.data }.collect { prefs ->
    if (prefs.cloudEnabled) {
      val client = Client.withToken(prefs.cloudToken)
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
//                log("handleUpload", "metrics: ${metrics.size}, api: ${prefs.cloudApi}")
                CoroutineScope(Dispatchers.IO).launch {
                  try {
                    val resp =
                      client.uploadMetrics(prefs.cloudApi, metrics)
                    if (resp.status == HttpStatusCode.Created) {
                      db.sync_logQueries.transaction {
                        metrics.forEach {
                          db.sync_logQueries
                            .upsert(
                              id = id().toString(),
                              metricId = it.id.toString(),
                              dest = "cloud",
                              state = SyncLog.SyncState.Done.toString(),
                              t = now().toEpochMilliseconds(),
                            )
                        }
                      }
                    } else {
                      log("handleUpload", "some thing wrong: ${resp.status}")
                      postEvent(Type.Failed, "upload to cloud error: ${resp.status}")
                      db.sync_logQueries.transaction {
                        metrics.forEach {
                          db.sync_logQueries
                            .upsert(
                              id = id().toString(),
                              metricId = it.id.toString(),
                              dest = "cloud",
                              state = SyncLog.SyncState.Failed.toString(),
                              t = now().toEpochMilliseconds(),
                            )
                        }
                      }
                    }
                  } catch (e: Exception) {
                    log("handleUpload", "caught exception: $e")
                    postEvent(Type.Failed, "upload to cloud error: ${e.message}")
                    db.sync_logQueries.transaction {
                      metrics.forEach {
                        db.sync_logQueries
                          .upsert(
                            id = id().toString(),
                            metricId = it.id.toString(),
                            dest = "cloud",
                            state = SyncLog.SyncState.Failed.toString(),
                            t = now().toEpochMilliseconds(),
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
    } else {
      uploadJob?.cancel()
    }
  }
}
