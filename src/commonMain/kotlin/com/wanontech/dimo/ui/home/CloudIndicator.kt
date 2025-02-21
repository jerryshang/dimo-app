package com.wanontech.dimo.ui.home

import androidx.compose.animation.Animatable
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.LocalCloudState
import com.wanontech.dimo.ui.LocalUpdateCloudState
import com.wanontech.dimo.ui.PushState
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.seconds

@Composable
fun CloudIndicator(modifier: Modifier = Modifier) {
  val cloudState = LocalCloudState.current
  val updateCloudState = LocalUpdateCloudState.current
  val idleSeconds = 3.seconds

  val colorAnimation = remember { Animatable(Colors.iconOnColorDisabled) }

  LaunchedEffect(cloudState) {
    when (cloudState.pushState) {
      is PushState.Uploading -> {
        colorAnimation.snapTo(Colors.supportInfo)
      }

      PushState.Offline -> colorAnimation.snapTo(Colors.iconOnColorDisabled)
      PushState.Idle -> colorAnimation.snapTo(Colors.iconSecondary)
      is PushState.Error -> colorAnimation.snapTo(Colors.supportWarning)
    }
  }

  LaunchedEffect(cloudState) {
    while (cloudState.pushState is PushState.Uploading) {
      delay(200)
      if (Clock.System.now() - cloudState.pushState.t > idleSeconds) {
        updateCloudState(cloudState.copy(pushState = PushState.Idle))
        break
      }
    }
  }

  val color =
    if (cloudState.enabled) {
      colorAnimation.value
    } else {
      Colors.iconOnColorDisabled
    }
  SvgIcon(
    name = "cloud--upload",
    tint = color,
    size = IconSize.Expressive,
    modifier = Modifier.padding(horizontal = Spacing.spacing03.dp),
  )
}
