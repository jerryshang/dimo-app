package com.wanontech.dimo.ui.shared

data class InputField<T>(
  val name: String,
  val value: String,
  val rule: (T) -> Boolean,
  val fromString: (String) -> T?,
  val toString: (T) -> String,
  val dirty: Boolean = false,
) {
  fun value(): T? = fromString(value)
}
