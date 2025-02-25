package com.wanontech.dimo.ui.events

import androidx.compose.runtime.Composable
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors
import dev.tireless.meh.theme.MehTheme

@Composable
fun Event.Level.color() =
  when (this) {
    Event.Level.Debug -> Colors.idle
    Event.Level.Info -> Colors.active
    Event.Level.Warning -> Colors.warning
    Event.Level.Error -> Colors.error
  }

fun Event.Level.toastLevel() =
  when (this) {
    Event.Level.Info -> ToastType.Normal
    Event.Level.Warning -> ToastType.Warning
    Event.Level.Error -> ToastType.Error
    // should not happen
    Event.Level.Debug -> ToastType.Normal
  }

@Composable
fun ToastType.color() =
  when (this) {
    ToastType.Normal -> MehTheme.colors.textPrimary
    ToastType.Warning -> MehTheme.colors.supportWarning
    ToastType.Error -> MehTheme.colors.supportError
    // should not happen
    ToastType.Info -> MehTheme.colors.textSecondary
    ToastType.Success -> MehTheme.colors.supportSuccess
  }

fun Event.toToast() =
  Toast(
    id = id.toString(),
    type = level.toastLevel(),
    message = "$message${if (occurs > 1) " x $occurs" else ""}",
  )
