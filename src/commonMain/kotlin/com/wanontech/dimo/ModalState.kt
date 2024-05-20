package com.wanontech.dimo

sealed interface ModalState {
  data object None : ModalState

  data object Device : ModalState

  data object Module : ModalState

  data class TargetsAdd(val ein: String) : ModalState

  data object Targets : ModalState

  data object Settings : ModalState
}
