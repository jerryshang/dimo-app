package com.wanontech.dimo.cloud

import android.content.Context
import android.util.Log
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.jsonSerde
import io.github.aakira.napier.Napier
import kotlinx.serialization.encodeToString
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.uuid.Uuid

actual class MqttCloudDataService actual constructor(
  private val host: String,
  private val port: Int,
  private val topic: String,
  private val username: String?,
  private val password: String?,
) : CloudDataService,
  KoinComponent {
  private val connecting = AtomicBoolean(false)
  private val applicationContext: Context by inject()
  private var client: MqttAndroidClient =
    MqttAndroidClient(
      applicationContext,
      "tcp://$host:$port",
      "dimo",
    ).apply {
      setCallback(
        object : MqttCallback {
          override fun messageArrived(
            topic: String?,
            message: MqttMessage?,
          ) {
            Log.d("paho", "Receive message: $message from topic: $topic")
          }

          override fun connectionLost(cause: Throwable?) {
            Log.d("paho", "Connection lost $cause")
          }

          override fun deliveryComplete(token: IMqttDeliveryToken?) {
          }
        },
      )
    }
  private val options =
    MqttConnectOptions().apply {
      if (username?.isNotBlank() == true) {
        userName = username
      }
      password = this@MqttCloudDataService.password?.toCharArray() ?: charArrayOf()
    }

  init {
    connecting.set(true)
    client.connect(
      options,
      applicationContext,
      object : IMqttActionListener {
        override fun onSuccess(asyncActionToken: IMqttToken?) {
          connecting.set(false)
          Log.d("paho", "Connection success")
        }

        override fun onFailure(
          asyncActionToken: IMqttToken?,
          exception: Throwable?,
        ) {
          connecting.set(false)
          Log.d("paho", "Connection failure")
        }
      },
    )
  }

  actual override suspend fun uploadMetrics(
    metrics: List<Metric>,
    callback: (Uuid, Boolean) -> Unit,
  ) {
    metrics.forEach {
      val message = MqttMessage()
      if (it.ssi > 0) {
        Napier.d("ssi: ${it.ssi}")
        Napier.d("ssi to publish: ${it.toMetricPayload().ssi}")
      }
      message.payload = jsonSerde.encodeToString(it.toMetricPayload()).toByteArray()
      message.qos = 0
      message.isRetained = true
      try {
        if (!client.isConnected) {
          Log.d("paho", "Client not connected")
          if (!connecting.getAndSet(true)) {
            Log.d("paho", "try to reconnect")
            client.connect(
              options,
              applicationContext,
              object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                  connecting.set(false)
                  Log.d("paho", "Connection success")
                }

                override fun onFailure(
                  asyncActionToken: IMqttToken?,
                  exception: Throwable?,
                ) {
                  connecting.set(false)
                  Log.d("paho", "Connection failure")
                }
              },
            )
          }
          callback(Uuid.parse(it.id.toString()), false)
          return
        }
        client
          .publish(
            topic,
            message,
            null,
            object : IMqttActionListener {
              override fun onSuccess(asyncActionToken: IMqttToken?) {
                Log.d("paho", "${it.id} published to $topic")
                callback(Uuid.parse(it.id.toString()), true)
              }

              override fun onFailure(
                asyncActionToken: IMqttToken?,
                exception: Throwable?,
              ) {
                Log.d("paho", "Failed to publish ${it.id} to $topic")
                callback(Uuid.parse(it.id.toString()), false)
              }
            },
          )
      } catch (e: Exception) {
        Log.e("paho", "Exception when publishing ${it.id} to $topic", e)
        callback(Uuid.parse(it.id.toString()), false)
      }
    }
  }
}
