package com.wanontech.dimo.ui

data class UiState(
  val events: EventsLayoutMode = EventsLayoutMode.Floating,
  val engineeringFloating: Boolean = false,
  val screen: Screen = Screen.Home,
  val modal: Modal = Modal.None,
) {
  fun update(mode: Mode) =
    when (mode) {
      is EventsLayoutMode -> copy(events = mode)
      is Modal -> copy(modal = mode)
      is Screen -> copy(screen = mode)
    }

  companion object {
    val Default = UiState()
  }

  sealed interface Mode
}

enum class EventsLayoutMode : UiState.Mode {
  Fixed,
  Floating,
}

enum class Modal : UiState.Mode {
  None,
  Prefs,
  Events,
  License,
  BoardConfig,
  Subjects,
  Metrics,
  GammaPrefs,
}

sealed class Screen : UiState.Mode {
  data object Landing : Screen()

  data object Home : Screen()

  data object Prefs : Screen()

  data object Subjects : Screen()

  data class History(
    val currentOnly: Boolean,
    // as popup when switch to detect mode
    val popup: Boolean = false,
  ) : Screen()
}
