package com.wanontech.dimo.di

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.vehicle.DjiDataListener
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual fun appModules() =
  listOf(
    globals,
  ) + payloadModule

val globals =
  module {
    single { MutableSharedFlow<PackedMessage>() }
    singleOf(::EventManager)
  }

val payloadModule =
  module {
    singleOf(::DjiDataListener)
  }
