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
import com.wanontech.dimo.ui.CloudState
import com.wanontech.dimo.ui.LocalCloudState
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.Cloud
import compose.icons.tablericons.CloudOff

@Composable
fun DeviceBar(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val cloudEnabled = prefs.cloud.uploadEnabled
  val cloudState = LocalCloudState.current

  val colorAnimation = remember { Animatable(Colors.Neutral.elementActive) }

  LaunchedEffect(cloudState) {
    when (cloudState) {
      CloudState.Uploading ->
        colorAnimation.animateTo(
          targetValue = Colors.Neutral.success,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 1000, easing = LinearEasing),
              repeatMode = RepeatMode.Reverse,
            ),
        )

      CloudState.Offline -> colorAnimation.snapTo(Colors.Neutral.elementInactive)
      CloudState.Idle -> colorAnimation.snapTo(Colors.Neutral.elementActive)
      CloudState.Error -> colorAnimation.snapTo(Colors.Neutral.error)
      CloudState.Disabled -> TODO()
    }
  }

  Row(
    modifier = modifier.padding(horizontal = Sizes.barGutter),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
  ) {
    Crossfade(targetState = cloudEnabled) { enabled ->
      if (enabled) {
        Icon(
          imageVector = TablerIcons.Cloud,
          contentDescription = null,
          tint = colorAnimation.value,
          modifier = Modifier.size(Sizes.icon),
        )
      } else {
        Icon(
          imageVector = TablerIcons.CloudOff,
          contentDescription = null,
          tint = Colors.Neutral.elementInactive,
          modifier = Modifier.size(Sizes.icon),
        )
      }
    }
  }
}
