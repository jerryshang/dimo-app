package com.wanontech.dimo.update

import com.wanontech.dimo.defaults
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy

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
            BasicAuthCredentials(username = defaults.updater.subject ?: "", password = defaults.updater.credential ?: "")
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

  suspend fun listReleases(): HttpResponse = _client.get(defaults.updater.endpoint + "/dimo")
}
