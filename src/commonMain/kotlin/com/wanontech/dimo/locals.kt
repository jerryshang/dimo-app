@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo

import androidx.compose.runtime.compositionLocalOf

val LocalEvents = compositionLocalOf<List<Event>> { error("") }
val LocalEventsHolder = compositionLocalOf<EventManager> { error("") }
// val LocalEventsHolder = compositionLocalOf<(List<Event>) -> Unit> { error("") }
