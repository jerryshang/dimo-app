package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.jsonSerde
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
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json

class CloudService private constructor(
  private val token: String,
) {
  companion object {
    private var holder: Pair<String, CloudService>? = null

    fun withToken(token: String) =
      if (holder?.first == token) {
        holder!!.second
      } else {
        CloudService(token).also {
          holder = token to it
        }
      }
  }

  private val _client =
    HttpClient(CIO) {
      install(Auth) {
        basic {
          credentials {
            BasicAuthCredentials(username = "", password = token)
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

  suspend fun uploadMetrics(
    url: String,
    metrics: List<Metric>,
  ): HttpResponse =
    _client
      .post("$url/cloud/metrics") {
        contentType(ContentType.Application.Json)
        setBody(metrics)
      }
}
