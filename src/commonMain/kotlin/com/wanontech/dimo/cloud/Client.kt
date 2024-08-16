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

class Client private constructor(
  private val token: String,
) {
  companion object {
    private var holder: Pair<String, Client>? = null

    fun withToken(token: String) = if (holder?.first == token) holder!!.second else Client(token).also { holder = token to it }
  }

  val httpClient =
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

  suspend fun uploadMetrics(
    url: String,
    metrics: List<Metric>,
  ): HttpResponse =
    httpClient
      .post("$url/metrics") {
        contentType(ContentType.Application.Json)
        setBody(metrics)
      }
}
