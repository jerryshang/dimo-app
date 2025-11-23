package com.wanontech.dimo.update

import com.wanontech.dimo.defaults
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.http.encodeURLPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy

private const val CUSTOMER_HEADER = "X-Customer"

object UpdaterService {
  @OptIn(ExperimentalSerializationApi::class)
  private val _client =
    HttpClient(CIO) {
      install(HttpTimeout) {
        requestTimeoutMillis = 3600000
        connectTimeoutMillis = 60000
        socketTimeoutMillis = 3600000
      }
      install(Auth) {
        basic {
          credentials {
            BasicAuthCredentials(username = "", password = defaults.updater.credential ?: "")
          }
        }
      }
      install(ContentNegotiation) {
        json(
          Json {
            prettyPrint = true
            isLenient = true
            encodeDefaults = true
            ignoreUnknownKeys = true
            namingStrategy = JsonNamingStrategy.SnakeCase
          },
        )
      }
    }

  val client get() = _client

  suspend fun listReleases(): HttpResponse =
    _client.get("${otaBasePath()}") {
      otaHeaders()
    }

  suspend fun downloadRelease(
    versionName: String,
    block: suspend (HttpResponse) -> Unit,
  ) {
    _client
      .prepareGet("${otaBasePath()}/${versionName.encodeURLPath()}") {
        otaHeaders()
      }.execute(block)
  }

  private fun HttpRequestBuilder.otaHeaders() {
    defaults.updater.subject?.ifBlank { null }?.let {
      header(CUSTOMER_HEADER, it)
    }
  }

  private fun otaBasePath(): String {
    val endpoint =
      defaults.updater.endpoint
        .trim()
        .trimEnd('/')
        .ifBlank { null }
        ?: error("Updater endpoint not configured")
    val product =
      defaults.updater.product?.ifBlank { null }
        ?: error("Updater product not configured")
    val module =
      defaults.updater.module?.ifBlank { null }
        ?: error("Updater module not configured")
    return listOf(endpoint, product, module).joinToString(separator = "/")
  }
}
