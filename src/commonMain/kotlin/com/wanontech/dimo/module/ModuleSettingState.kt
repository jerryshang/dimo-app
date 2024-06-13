package com.wanontech.dimo.module

/**
 * request/response state for module's state, like
 * - alpha
 *   - func para
 *   - rf para
 */
enum class ModuleSettingState {
  /**
   * initial state
   */
  Unspecified,

  /**
   * when first connected, a query message will be sent
   */
  FirstQuerySent,

  /**
   * user triggered setting query
   */
  QuerySent,

  /**
   * update module settings
   */
  UpdateSent,

  /**
   * for alpha, here is an ack message for the request message
   */
  Acknowledged,

  /**
   *
   */
  Ready,

  /**
   *
   */
  Obsoleted,

  /**
   * if timeout
   */
  Unknown,
}
