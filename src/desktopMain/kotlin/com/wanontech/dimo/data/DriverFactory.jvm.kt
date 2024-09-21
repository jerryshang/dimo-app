package com.wanontech.dimo.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.cash.sqldelight.logs.LogSqliteDriver
import io.github.aakira.napier.Napier
import java.io.File

// import io.github.aakira.napier.Napier

actual class DriverFactory {
  actual fun createDriver(): SqlDriver {
    val driver =
      LogSqliteDriver(JdbcSqliteDriver(url = "jdbc:sqlite:$DATABASE_FILE")) {
//        Napier.v(it)
      }
    val schema = Database.Schema
    Napier.v("schema version: ${schema.version}")
    if (!File(DATABASE_FILE).exists()) {
      Napier.v("create new db file")
      schema.create(driver)
    } else {
      val currentVersion =
        driver
          .executeQuery(null, "PRAGMA user_version", { cursor ->
            if (cursor.next().value) {
              QueryResult.Value(cursor.getLong(0) ?: 0L)
            } else {
              QueryResult.Value(0L)
            }
          }, 0)
          .value

      Napier.v("migrate from version: $currentVersion")
      schema.migrate(driver, currentVersion, schema.version)
    }
    driver.execute(null, "PRAGMA user_version = ${schema.version}", 0)

    return driver
  }
}
