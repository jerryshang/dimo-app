package com.wanontech.dimo

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

actual open class ViewModel {
  actual val viewModelScope: CoroutineScope = CoroutineScope(SupervisorJob())
}
