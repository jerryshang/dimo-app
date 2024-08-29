package com.wanontech.dimo.domain

/**
 * https://developer.dji.com/cn/api-reference-v5/android-api/Components/IPayloadCenter/IPayloadCenter.html#ipayloadcenter_payloadindextype_inline
 */
enum class PayloadPosition {
  LEFT_OR_MAIN,
  RIGHT,
  UP,
  EXTERNAL,
  Unspecified,
  ;

  companion object {
    fun selectable() = entries.filterNot { it == Unspecified }

    fun of(code: String?) = entries.firstOrNull { it.name == code?.uppercase() } ?: LEFT_OR_MAIN
  }
}
