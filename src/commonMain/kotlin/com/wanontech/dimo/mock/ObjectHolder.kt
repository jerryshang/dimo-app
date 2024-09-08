package com.wanontech.dimo.mock

class ObjectHolder<T>(
  initialValue: T? = null,
) {
  private var value: T? = initialValue

  fun get() = value

  fun set(newValue: T?) {
    value = newValue
  }

  operator fun getValue(
    thisRef: Any?,
    property: kotlin.reflect.KProperty<*>,
  ): T? = value

  operator fun setValue(
    thisRef: Any?,
    property: kotlin.reflect.KProperty<*>,
    newValue: T?,
  ) {
    value = newValue
  }
}
