package com.wanontech.dimo.data

import app.cash.sqldelight.db.SqlDriver
import com.wanontech.dimo.BASE_NAME

const val DATABASE_FILE = "$BASE_NAME.db"

expect class DriverFactory {
  fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): Database {
  val driver = driverFactory.createDriver()
  val database = Database(driver)

  return database
}
