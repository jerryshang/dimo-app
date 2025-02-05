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
    eventManager.post(message = Res.string.event_dji_sdk_registering)
  }

  override fun onInitProcess(
    event: DJISDKInitEvent?,
    totalProcess: Int,
  ) {
    Napier.v("onInitProcess: ")
    if (event == DJISDKInitEvent.INITIALIZE_COMPLETE) {
      SDKManager.getInstance().registerApp()
    }
  }

  override fun onRegisterSuccess() {
    Napier.v("onRegisterSuccess")
    eventManager.post(message = Res.string.event_dji_sdk_registered)
    boardConfigStream.value =
      boardConfigStream.value.copy(adaptor = BoardAdaptor.Dji(prefsStream.value.board.payloadPosition))
  }

  override fun onRegisterFailure(error: IDJIError?) {
    Napier.v("onRegisterFailure")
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
