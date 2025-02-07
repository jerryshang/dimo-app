package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.jsonSerde
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class HttpCloudDataService private constructor(
  private val credential: String,
  private val subject: String? = null,
  private val endpoint: String? = null,
) : CloudDataService {
  companion object {
    private var holder: Pair<String, HttpCloudDataService>? = null

    fun instance(
      credential: String,
      subject: String? = null,
      endpoint: String? = null,
    ) = if (holder?.first == credential) {
      holder!!.second
    } else {
      HttpCloudDataService(credential, subject, endpoint).also {
        holder = credential to it
      }
    }
  }

  private val _client =
    HttpClient(CIO) {
      install(Auth) {
        basic {
          credentials {
            BasicAuthCredentials(username = subject ?: "", password = credential)
          }
          realm = "dimo"
        }
      }
      install(ContentNegotiation) {
        json(jsonSerde)
      }
      install(Logging) {
        logger = Logger.DEFAULT
        level = LogLevel.HEADERS
      }
    }

  val client get() = _client

  @OptIn(ExperimentalUuidApi::class)
  override suspend fun uploadMetrics(
    metrics: List<Metric>,
    callback: (Uuid, Boolean) -> Unit,
  ) {
    try {
      val resp =
        _client
          .post("$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(metrics)
          }
      metrics.forEach { callback(Uuid.parse(it.id.toString()), resp.status.value == 201) }
    } catch (e: Exception) {
      Napier.e("uploadMetrics", e)
      metrics.forEach { callback(Uuid.parse(it.id.toString()), false) }
    }
  }
}
