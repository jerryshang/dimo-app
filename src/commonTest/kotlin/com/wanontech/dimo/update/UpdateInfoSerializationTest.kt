package com.wanontech.dimo.update

import kotlinx.serialization.builtins.ListSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class UpdateInfoSerializationTest {
  @Test
  fun `camelCase ota payload decodes`() {
    val payload =
      """
      [
        {
          "product": "dimo",
          "module": "app",
          "versionName": "25.11-b440",
          "versionCode": 440,
          "customer": "wa",
          "buildType": "release",
          "fileName": "dimo-25.11-b440.wa.release.apk",
          "sizeBytes": 123456,
          "lastModifiedEpochMillis": 1730000000000,
          "downloadUrl": "/dimo/app/25.11-b440"
        }
      ]
      """.trimIndent()

    val releases = updaterJson.decodeFromString(ListSerializer(UpdateInfo.serializer()), payload)

    assertEquals(1, releases.size)
    val release = releases.single()
    assertEquals("dimo", release.product)
    assertEquals("app", release.module)
    assertEquals("25.11-b440", release.versionName)
    assertEquals(440, release.versionCode)
    assertEquals("wa", release.customer)
    assertEquals("release", release.buildType)
    assertEquals("dimo-25.11-b440.wa.release.apk", release.fileName)
    assertEquals(123456, release.sizeBytes)
    assertEquals(1730000000000, release.lastModifiedEpochMillis)
    assertEquals("/dimo/app/25.11-b440", release.downloadUrl)
  }
}
