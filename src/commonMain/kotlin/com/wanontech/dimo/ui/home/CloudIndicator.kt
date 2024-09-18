package com.wanontech.dimo.ui.home

import androidx.compose.animation.Animatable
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.LocalCloudState
import com.wanontech.dimo.ui.LocalUpdateCloudState
import com.wanontech.dimo.ui.PushState
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.CloudOff
import compose.icons.tablericons.CloudUpload
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.seconds

@Composable
fun CloudIndicator(modifier: Modifier = Modifier) {
  val cloudState = LocalCloudState.current
  val updateCloudState = LocalUpdateCloudState.current
  val idleSeconds = 3.seconds

  val colorAnimation = remember { Animatable(Colors.Dark.active) }

  LaunchedEffect(cloudState) {
    when (cloudState.pushState) {
      is PushState.Uploading -> {
        colorAnimation.snapTo(Colors.Dark.active)
        colorAnimation.animateTo(
          targetValue = Colors.success,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 1000, easing = LinearEasing),
              repeatMode = RepeatMode.Reverse,
            ),
        )
      }

      PushState.Offline -> colorAnimation.snapTo(Colors.Dark.disabled)
      PushState.Idle -> colorAnimation.snapTo(Colors.Dark.idle)
      is PushState.Error -> colorAnimation.snapTo(Colors.error)
    }
  }

  LaunchedEffect(cloudState) {
    while (cloudState.pushState is PushState.Uploading) {
      delay(1000)
      if (Clock.System.now() - cloudState.pushState.t > idleSeconds) {
        updateCloudState(cloudState.copy(pushState = PushState.Idle))
        break
      }
    }
  }

  Row(
    modifier = modifier.padding(horizontal = Sizes.barPadding),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
  ) {
    Crossfade(targetState = cloudState.enabled) { enabled ->
      if (enabled) {
        Icon(
          imageVector = TablerIcons.CloudUpload,
          contentDescription = null,
          tint = colorAnimation.value,
          modifier = Modifier.size(Sizes.icon),
        )
      } else {
        Icon(
          imageVector = TablerIcons.CloudOff,
          contentDescription = null,
          tint = Colors.Dark.idle,
          modifier = Modifier.size(Sizes.icon),
        )
      }
    }
  }
}
