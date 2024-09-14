package com.wanontech.dimo.ui

data class UiState(
  val events: EventsLayoutMode = EventsLayoutMode.Floating,
  val engineeringFloating: Boolean = false,
) {
  fun update(mode: Mode) =
    when (mode) {
      is EventsLayoutMode -> copy(events = mode)
      else -> TODO()
    }

  companion object {
    val Default = UiState()
  }

  sealed interface Mode
}

enum class EventsLayoutMode : UiState.Mode {
  /**
   * fixed at top bar
   */
  Fixed,

  /**
   * floating at left center
   */
  Floating,
}
