package com.wanontech.dimo.ui.events

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors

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
    ToastType.Normal -> Colors.Dark.idle
    ToastType.Warning -> Colors.warning
    ToastType.Error -> Colors.error
    // should not happen
    ToastType.Info -> Colors.Dark.idle
    ToastType.Success -> Colors.success
  }

fun Event.toToast() =
  Toast(
    id = id.toString(),
    type = level.toastLevel(),
    message = "$message${if (occurs > 1) " x $occurs" else ""}",
  )
