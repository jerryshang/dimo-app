package com.wanontech.dimo

import com.benasher44.uuid.Uuid
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule

@OptIn(ExperimentalSerializationApi::class)
val jsonSerde =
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
  }
