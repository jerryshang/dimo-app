package com.wanontech.dimo

expect fun shutdown(): Unit

expect val defaults: FlavoredDefaults

expect fun readJsonFile(fileName: String): String

expect fun currentVersionCode(): Long
