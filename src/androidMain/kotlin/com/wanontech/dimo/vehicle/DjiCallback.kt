package com.wanontech.dimo.vehicle

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.BoardAdaptor
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_sdk_registered
import com.wanontech.dimo.resources.event_dji_sdk_registering
import dji.v5.common.error.IDJIError
import dji.v5.common.register.DJISDKInitEvent
import dji.v5.manager.SDKManager
import dji.v5.manager.interfaces.SDKManagerCallback
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

class DjiCallback :
  SDKManagerCallback,
  KoinComponent {
  private val eventManager by inject<EventManager>()
  private val prefsStream: StateFlow<UserPreferences> by inject(named("prefs"))
  private val boardConfigStream by inject<MutableStateFlow<BoardConfig>>(named("boardConfig"))

  init {
    try {
      eventManager.post(message = Res.string.event_dji_sdk_registering)
    } catch (e: Exception) {
      Napier.e("Failed to post DJI registration event: ${e.message}", e)
    }
  }

  override fun onInitProcess(
    event: DJISDKInitEvent?,
    totalProcess: Int,
  ) {
    try {
      Napier.v("onInitProcess: event=$event, progress=$totalProcess")
      if (event == DJISDKInitEvent.INITIALIZE_COMPLETE) {
        Napier.i("DJI SDK initialization complete, registering app...")
        SDKManager.getInstance().registerApp()
      }
    } catch (e: Exception) {
      Napier.e("Error in onInitProcess: ${e.message}", e)
      eventManager.post(
        level = com.wanontech.dimo.Event.Level.Error,
        message = "DJI SDK initialization process failed: ${e.message}",
      )
    }
  }

  override fun onRegisterSuccess() {
    try {
      Napier.i("DJI SDK registered successfully")
      eventManager.post(message = Res.string.event_dji_sdk_registered)
      boardConfigStream.value =
        boardConfigStream.value.copy(adaptor = BoardAdaptor.Dji(prefsStream.value.board.payloadPosition))
    } catch (e: Exception) {
      Napier.e("Error in onRegisterSuccess: ${e.message}", e)
    }
  }

  override fun onRegisterFailure(error: IDJIError?) {
    Napier.e("DJI SDK registration failed: ${error?.description()}")
    eventManager.post(
      level = com.wanontech.dimo.Event.Level.Error,
      message = "DJI SDK registration failed. App will continue in mock mode.",
    )
  }

  override fun onProductConnect(productId: Int) {
    Napier.v("onProductConnect")
  }

  override fun onProductDisconnect(productId: Int) {
    Napier.v("onProductDisconnect")
  }

  override fun onProductChanged(productId: Int) {
    Napier.v("onProductChanged")
  }

  override fun onDatabaseDownloadProgress(
    current: Long,
    total: Long,
  ) {
    Napier.v("onDatabaseDownloadProgress: ${current / total}")
  }
}
