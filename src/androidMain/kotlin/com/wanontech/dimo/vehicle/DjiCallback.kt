package com.wanontech.dimo.vehicle

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.module.ModuleAdaptor
import com.wanontech.dimo.module.ModuleConfig
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_sdk_registered
import dji.v5.common.error.IDJIError
import dji.v5.common.register.DJISDKInitEvent
import dji.v5.manager.SDKManager
import dji.v5.manager.interfaces.SDKManagerCallback
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DjiCallback(
  private val em: EventManager,
  private val prefsStream: StateFlow<UserPreferences>,
  private val moduleConfigStream: MutableStateFlow<ModuleConfig>,
) : SDKManagerCallback {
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
    em.post(res = Res.string.event_dji_sdk_registered)
    moduleConfigStream.value =
      moduleConfigStream.value.copy(adaptor = ModuleAdaptor.Dji(prefsStream.value.module.payloadPosition))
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
