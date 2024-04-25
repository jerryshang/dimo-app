package com.wanontech.dimo.module

/**
 * marker opacity: measure /100
 */
enum class SignalStrength(val measure: Int) {
  Strong(100),
  Normal(80),
  Weak(50),
  Lost(10),
  Unknown(0),
}
