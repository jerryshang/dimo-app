package com.wanontech.dimo.cloud

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class EndpointDetails(
  val protocol: String,
  val domain: String,
  val port: Int,
  val path: String,
)

fun String.extractEndpointDetails(): EndpointDetails? =
  try {
    val encodedEndpoint =
      replace("{", URLEncoder.encode("{", StandardCharsets.UTF_8.toString()))
        .replace("}", URLEncoder.encode("}", StandardCharsets.UTF_8.toString()))
    val uri = URI(encodedEndpoint)

    val protocol = uri.scheme
    val domain = uri.host
    val port =
      if (uri.port == -1) {
        when (protocol) {
          "http" -> 80
          "https" -> 443
          "mqtt" -> 1883
          "mqtts" -> 8883
          else -> throw IllegalArgumentException("Unknown protocol: $protocol")
        }
      } else {
        uri.port
      }
    val encodedPath = uri.path ?: ""
    val path = URLDecoder.decode(encodedPath, StandardCharsets.UTF_8.toString())

    EndpointDetails(protocol, domain, port, path)
  } catch (e: Exception) {
    println("Error parsing endpoint: $this.  Error: ${e.message}")
    null
  }
