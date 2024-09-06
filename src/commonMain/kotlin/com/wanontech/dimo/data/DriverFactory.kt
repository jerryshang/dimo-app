package com.wanontech.dimo.data

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
  fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): Database {
  val driver = driverFactory.createDriver()
  val database = Database(driver)

  Database.Schema.migrate(
    driver = driver,
    oldVersion = 0,
    newVersion = 1,
  )

  return database
}
