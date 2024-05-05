package com.wanontech.dimo

sealed interface ModalState {
  data object None : ModalState

  data object Device : ModalState

  data object Module : ModalState

  data class Targets(val ein: String) : ModalState

  data object Settings : ModalState
}
