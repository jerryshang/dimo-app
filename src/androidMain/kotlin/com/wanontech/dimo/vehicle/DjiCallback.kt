package com.wanontech.dimo.vehicle

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.module.ModuleAdaptor
import com.wanontech.dimo.module.ModuleConfig
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_sdk_registered
import com.wanontech.helper.log
import dji.v5.common.error.IDJIError
import dji.v5.common.register.DJISDKInitEvent
import dji.v5.manager.SDKManager
import dji.v5.manager.interfaces.SDKManagerCallback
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
    log("onInitProcess: ")
    if (event == DJISDKInitEvent.INITIALIZE_COMPLETE) {
      SDKManager.getInstance().registerApp()
    }
  }

  override fun onRegisterSuccess() {
    log("onRegisterSuccess: ")
    em.post(res = Res.string.event_dji_sdk_registered)
    moduleConfigStream.value =
      moduleConfigStream.value.copy(adaptor = ModuleAdaptor.Dji(prefsStream.value.module.payloadPosition))
  }

  override fun onRegisterFailure(error: IDJIError?) {
    log("onRegisterFailure: ")
  }

  override fun onProductConnect(productId: Int) {
    log("onProductConnect: ")
  }

  override fun onProductDisconnect(productId: Int) {
    log("onProductDisconnect: ")
  }

  override fun onProductChanged(productId: Int) {
    log("onProductChanged: ")
  }

  override fun onDatabaseDownloadProgress(
    current: Long,
    total: Long,
  ) {
    log("onDatabaseDownloadProgress: ${current / total}")
  }
}
