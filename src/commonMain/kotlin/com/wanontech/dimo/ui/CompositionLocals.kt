@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui

import androidx.compose.runtime.compositionLocalOf
import com.dokar.sonner.ToasterState
import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.ModuleConfig

val LocalEvents = compositionLocalOf<List<Event>> { error("") }
val LocalEventsHolder = compositionLocalOf<EventManager> { error("") }
val LocalToaster = compositionLocalOf<ToasterState> { error("") }

val LocalSwitchScreen = compositionLocalOf<(ScreenState) -> Unit> { error("") }

val LocalFocusedEin = compositionLocalOf<String> { error("") }
val LocalFocusOnEin = compositionLocalOf<(String) -> Unit> { error("") }

val LocalPrefs = compositionLocalOf<UserPreferences> { error("") }
val LocalUpdatePrefs = compositionLocalOf<(UserPreferences) -> Unit> { error("") }

val LocalModule = compositionLocalOf<Module> { error("") }
val LocalEnqueue = compositionLocalOf<(MessageContent) -> Unit> { error("") }
val LocalActions = compositionLocalOf<Actions> { error("") }

val LocalLimitedEnabled = compositionLocalOf<Boolean> { error("") }
val LocalUnlimit = compositionLocalOf<() -> Unit> { error("") }

val LocalModuleConfig = compositionLocalOf<ModuleConfig> { error("") }
val LocalUpdateModuleConfig = compositionLocalOf<(ModuleConfig) -> Unit> { error("") }
