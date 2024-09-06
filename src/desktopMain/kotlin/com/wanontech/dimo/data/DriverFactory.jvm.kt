package com.wanontech.dimo.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.cash.sqldelight.logs.LogSqliteDriver
import java.io.File

// import io.github.aakira.napier.Napier

actual class DriverFactory {
  actual fun createDriver(): SqlDriver {
    val driver =
      LogSqliteDriver(JdbcSqliteDriver(url = "jdbc:sqlite:$DATABASE_FILE")) {
//        Napier.v(it)
      }
    if (!File(DATABASE_FILE).exists()) {
      Database.Schema.create(driver)
    }
    return driver
  }
}
