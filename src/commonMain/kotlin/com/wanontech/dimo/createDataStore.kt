@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
  PreferenceDataStoreFactory.createWithPath(
    produceFile = { producePath().toPath() },
  )

@Suppress("ktlint:standard:property-naming")
internal const val dataStoreFileName = "$DB_FILE.preferences_pb"
