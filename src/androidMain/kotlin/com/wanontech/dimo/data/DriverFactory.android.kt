package com.wanontech.dimo.data

import android.content.Context
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.logs.LogSqliteDriver

actual class DriverFactory(
  private val context: Context,
) {
  actual fun createDriver(): SqlDriver =
    LogSqliteDriver(
      AndroidSqliteDriver(
        Database.Schema,
        context,
        DATABASE_FILE,
        callback =
          AndroidSqliteDriver.Callback(
            Database.Schema,
            AfterVersion(
              afterVersion = 0,
              block = {
                it.execute(null, "PRAGMA journal_mode = MEMORY;", 0)
                it.execute(null, "PRAGMA synchronous = OFF;", 0)
              },
            ),
          ),
      ),
    ) {
//      Napier.v(it)
    }
}
