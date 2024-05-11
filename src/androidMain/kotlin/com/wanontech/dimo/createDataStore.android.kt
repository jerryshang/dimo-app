@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

fun createDataStore(context: Context): DataStore<Preferences> =
  createDataStore(
    producePath = { context.filesDir.resolve(dataStoreFileName).absolutePath },
  )
