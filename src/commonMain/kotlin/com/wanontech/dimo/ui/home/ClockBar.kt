package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import com.wanontech.helper.time
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock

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
    fontFamily = FontFamily.Monospace,
    style = Types.bold,
    color = Colors.Neutral.elementActive,
    textAlign = TextAlign.Right,
    modifier = modifier.padding(Sizes.barGutter),
  )
}
