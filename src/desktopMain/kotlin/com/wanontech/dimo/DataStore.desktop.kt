package com.wanontech.dimo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import java.nio.file.Paths

fun createDataStore(): DataStore<Preferences> =
  createDataStore(
    producePath = {
      val path = Paths.get(DATASTORE_FILE).toAbsolutePath().toString()
      path
    },
  )
