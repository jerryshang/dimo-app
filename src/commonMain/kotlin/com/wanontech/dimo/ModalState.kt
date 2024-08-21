package com.wanontech.dimo

sealed interface ModalState {
  data object None : ModalState

  data object Device : ModalState

  data object Module : ModalState

  data object Settings : ModalState
}
