package com.wanontech.dimo.cloud

import com.benasher44.uuid.Uuid
import com.wanontech.dimo.domain.Metric
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule

class CloudService private constructor(
  private val token: String,
) {
  companion object {
    private var holder: Pair<String, CloudService>? = null

    fun withToken(token: String) = if (holder?.first == token) holder!!.second else CloudService(token).also { holder = token to it }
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
        json(
          Json {
            prettyPrint = true
            isLenient = true
            encodeDefaults = true
            ignoreUnknownKeys = true
            allowSpecialFloatingPointValues = true

            serializersModule =
              SerializersModule {
                contextual(Uuid::class) {
                  object : KSerializer<Uuid> {
                    override val descriptor: SerialDescriptor
                      get() = PrimitiveSerialDescriptor("Uuid", PrimitiveKind.STRING)

                    override fun deserialize(decoder: Decoder): Uuid = Uuid.fromString(decoder.decodeString())

                    override fun serialize(
                      encoder: Encoder,
                      value: Uuid,
                    ) = encoder.encodeString(value.toString())
                  }
                }
              }
          },
        )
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
