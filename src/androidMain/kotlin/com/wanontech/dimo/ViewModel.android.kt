package com.wanontech.dimo

import kotlinx.coroutines.CoroutineScope // org.jetbrains.kotlinx:kotlinx-coroutines-core
import androidx.lifecycle.ViewModel as AndroidXViewModel // androidx.lifecycle:lifecycle-viewmodel
import androidx.lifecycle.viewModelScope as androidXViewModelScope // androidx.lifecycle:lifecycle-viewmodel-ktx

actual open class ViewModel actual constructor() : AndroidXViewModel() {
  actual val viewModelScope: CoroutineScope = androidXViewModelScope
}
