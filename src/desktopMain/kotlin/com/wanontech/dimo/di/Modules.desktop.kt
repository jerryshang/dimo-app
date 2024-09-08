package com.wanontech.dimo.di

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.domain.PackedMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual fun appModules(): List<Module> =
  listOf(
    globals,
  )

val globals =
  module {
    single { MutableSharedFlow<PackedMessage>() }
    singleOf(::EventManager)
  }
