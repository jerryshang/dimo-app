package com.wanontech.dimo.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.logs.LogSqliteDriver
import com.wanontech.dimo.DB_FILE

// import io.github.aakira.napier.Napier

actual class DriverFactory(
  private val context: Context,
) {
  actual fun createDriver(): SqlDriver =
    LogSqliteDriver(AndroidSqliteDriver(Database.Schema, context, DB_FILE)) {
//      Napier.v(it)
    }
}
