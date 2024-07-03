package com.wanontech.dimo.di

import com.wanontech.dimo.Platform
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val platformModule =
  module {
    singleOf(::Platform)
  }
