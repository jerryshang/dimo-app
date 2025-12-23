package com.wanontech.dimo.ui

import androidx.compose.runtime.compositionLocalOf
import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.PollingState
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.ui.map.GridMode
import com.wanontech.dimo.update.ReleaseState
import kotlin.uuid.Uuid

// send message to board and device
val LocalEnqueue = compositionLocalOf<(MessageContent) -> Unit> { error("") }
val LocalEnqueueRaw = compositionLocalOf<(String) -> Unit> { error("") }

// grouped common actions
val LocalActions = compositionLocalOf<Actions> { error("") }

// modal, layout, etc.
val LocalUiState = compositionLocalOf<UiState> { error("") }
val LocalUpdateUiState = compositionLocalOf<(UiState.Mode) -> Unit> { error("") }
val LocalNavigator = compositionLocalOf<AppNavigator> { error("") }

// events for notification and/or log
val LocalEvents = compositionLocalOf<List<Event>> { error("") }
val LocalEventsHolder = compositionLocalOf<EventManager> { error("") }

// user preferences
val LocalPrefs = compositionLocalOf<UserPreferences> { error("") }
val LocalUpdatePrefs = compositionLocalOf<(UserPreferences) -> Unit> { error("") }

val LocalMission = compositionLocalOf<Mission> { error("") }
val LocalMetrics = compositionLocalOf<List<Metric>> { error("") }

val LocalSubjects = compositionLocalOf<List<Subject>> { error("") }
val LocalActiveSubjects = compositionLocalOf<List<Subject>> { error("") }
val LocalSaveSubject = compositionLocalOf<(Subject) -> Unit> { error("") }
val LocalActivateSubject = compositionLocalOf<(Uuid) -> Unit> { error("") }
val LocalDeactivateSubject = compositionLocalOf<(Uuid) -> Unit> { error("") }

// focused subject, shared between indicator and map
val LocalFocusedEin = compositionLocalOf<String> { error("") }
val LocalFocusOnEin = compositionLocalOf<(String) -> Unit> { error("") }

// board runtime state and config(for mock mostly)
val LocalBoard = compositionLocalOf<Board> { error("") }
val LocalUpdateBoard = compositionLocalOf<(Board) -> Unit> { error("") }
val LocalBoardConfig = compositionLocalOf<BoardConfig> { error("") }
val LocalUpdateBoardConfig = compositionLocalOf<(BoardConfig) -> Unit> { error("") }

// device state
val LocalDevice = compositionLocalOf<Device> { error("") }

// cloudData for data uploading
val LocalCloudState = compositionLocalOf<CloudState> { error("") }
val LocalUpdateCloudState = compositionLocalOf<(CloudState) -> Unit> { error("") }

val LocalReleaseState = compositionLocalOf<ReleaseState> { error("") }
val LocalUpdateReleaseState = compositionLocalOf<(ReleaseState) -> Unit> { error("") }
val LocalCheckForUpdates = compositionLocalOf<() -> Unit> { error("") }

// others
// board beta
val LocalPolling = compositionLocalOf<PollingState> { error("") }
val LocalUpdatePolling = compositionLocalOf<(PollingState.PollingStatus) -> Unit> { error("") }

// desktop
val LocalSetBoardType = compositionLocalOf<(MountableType) -> Unit> { error("") }

// map
val LocalGridMode = compositionLocalOf<GridMode> { error("") }
val LocalUpdateGridMode = compositionLocalOf<(GridMode) -> Unit> { error("") }
