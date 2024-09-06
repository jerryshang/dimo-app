package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
  PreferenceDataStoreFactory.createWithPath(
    produceFile = { producePath().toPath() },
  )

internal const val DATASTORE_FILE = "$BASE_NAME.preferences_pb"
