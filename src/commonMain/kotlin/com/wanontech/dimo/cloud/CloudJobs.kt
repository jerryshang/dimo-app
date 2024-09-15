package com.wanontech.dimo.cloud

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.Event.Type
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.SyncLog
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_network_error
import com.wanontech.dimo.resources.event_upload_failed
import com.wanontech.dimo.ui.CloudState
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import com.wanontech.helper.log
import io.ktor.client.statement.request
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.utils.io.charsets.Charset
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
import org.jetbrains.compose.resources.StringResource
import java.net.SocketException
import java.nio.channels.UnresolvedAddressException

const val DEF_CLOUD_URL = "https://dimo.sniffly.cn/api"

// inited in server/src/main/resources/db/migration/V24.6.0__authn_tables.sql
const val DEF_CLOUD_TOKEN = "tFklHeiEpJLN4Aob"

@OptIn(ExperimentalCoroutinesApi::class)
suspend fun handleUpload(
  prefsStream: StateFlow<UserPreferences>,
  db: Database,
  postEvent: (type: Type, res: StringResource, params: Any) -> Unit,
  updateCloudState: (CloudState) -> Unit,
) = coroutineScope {
  var uploadJob: Job? = null

  prefsStream.mapLatest { it.cloud }.collect { prefs ->
    if (prefs.uploadEnabled) {
      val cloudService = CloudService.withToken(prefs.cloudToken)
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
                  try {
                    val resp =
                      cloudService.uploadMetrics(prefs.cloudUrl, metrics)
                    if (resp.status == HttpStatusCode.Created) {
                      updateCloudState(CloudState.Uploading)
                      db.syncLogQueries.transaction {
                        metrics.forEach {
                          db.syncLogQueries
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
                      updateCloudState(CloudState.Error)
                      if (resp.status != HttpStatusCode.BadRequest) {
                        postEvent(
                          Type.Failed,
                          Res.string.event_upload_failed,
                          resp.status,
                        )
                      } else {
                        val requestBody = resp.request.content as? OutgoingContent.ByteArrayContent
                        requestBody?.bytes()?.let {
                          log(
                            "handleUpload",
                            " ${resp.status}. metrics: $metrics, Request body: ${it.toString(Charset.defaultCharset())}",
                          )
                        }
                      }
                      db.syncLogQueries.transaction {
                        metrics.forEach {
                          db.syncLogQueries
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
                    updateCloudState(CloudState.Error)
                    log("handleUpload", "caught exception: $e")
                    val message: Any =
                      when (e) {
                        is UnresolvedAddressException, is SocketException -> Res.string.event_network_error
                        else -> e.message ?: e.toString()
                      }
                    postEvent(
                      Type.Failed,
                      Res.string.event_upload_failed,
                      message,
                    )
                    db.syncLogQueries.transaction {
                      metrics.forEach {
                        db.syncLogQueries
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
      uploadJob = null
    }
  }
}
