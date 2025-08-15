package com.wanontech.dimo.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wanontech.helper.time
import dev.tireless.meh.Text
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Typography
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun ClockBar(modifier: Modifier = Modifier) {
  var currentTime by remember { mutableStateOf(Clock.System.now().time) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(1000)
      currentTime = Clock.System.now().time
    }
  }

  Text(
    text = currentTime,
    style = Typography.bodyCompact01,
    color = MehTheme.colors.textPrimary,
    modifier = modifier,
  )
}
