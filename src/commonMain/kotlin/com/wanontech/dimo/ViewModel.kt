package com.wanontech.dimo

import kotlinx.coroutines.CoroutineScope // org.jetbrains.kotlinx:kotlinx-coroutines-core

expect open class ViewModel() {
  val viewModelScope: CoroutineScope
}
