package com.wanontech.dimo.ui.shared

data class InputFields(
  val holder: Map<String, InputField<out Any>>,
  val rule: (Map<String, InputField<Any>>) -> Boolean,
)
