package com.wanontech.dimo.module

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.Obstruction
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.alpha.AlphaMessageProcessor
import com.wanontech.dimo.board.beta.BetaMessageProcessor
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.helper.log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class DirectMessageProcessor(
  private val inStream: SharedFlow<MessageContent>,
  db: Database,
  em: EventManager,
  prefs: StateFlow<UserPreferences>,
  moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  outStream: MutableSharedFlow<MessageContent>,
  deviceStream: MutableStateFlow<Device>,
  boardStream: MutableStateFlow<Board>,
  missionStream: StateFlow<Mission>,
  subjectsStream: StateFlow<List<Subject>>,
  pollingStateStream: StateFlow<PollingState>,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
) {
  private val betaProcessor =
    BetaMessageProcessor(
      db = db,
//      em = em,
      prefs = prefs,
      moduleSettingStates = moduleSettingStates,
      outStream = outStream,
      boardStream = boardStream,
      deviceStream = deviceStream,
      missionStream = missionStream,
      subjectsStream = subjectsStream,
      pollingStateStream = pollingStateStream,
      updatePollingState = updatePollingState,
      omStream = MutableStateFlow(Obstruction.None),
    )

  private val alphaProcessor =
    AlphaMessageProcessor(
      db = db,
      em = em,
      prefs = prefs,
      moduleSettingStates = moduleSettingStates,
      outStream = outStream,
      deviceStream = deviceStream,
      boardStream = boardStream,
      missionStream = missionStream,
      subjectsStream = subjectsStream,
      omStream = MutableStateFlow(Obstruction.None),
    )

  suspend fun start(): Nothing =
    coroutineScope {
      log("MessageProcess.start", "Initializing message processor")
      inStream.collect {
        when (it) {
          is MessageEnb -> betaProcessor.processBetaMessage(it)

          is MessageAlpha -> alphaProcessor.processMessage(it)

          else -> log("i don't know what it is!!! $it")
        }
      }
    }
}
