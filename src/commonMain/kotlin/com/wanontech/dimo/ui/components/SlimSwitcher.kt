package com.wanontech.dimo.ui.components

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_mode_capture
import com.wanontech.dimo.resources.label_mode_detect
import com.wanontech.dimo.ui.theme.colorCaptureMode
import com.wanontech.dimo.ui.theme.colorDetectMode
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

enum class SwitchAnchor {
  Start,
  End,
  ;

  fun opposite() = if (this == Start) End else Start

  fun detecting() = this == End

  fun textAlign() = if (this == Start) Alignment.CenterEnd else Alignment.CenterStart

  fun textOffset() =
    when (this) {
      Start -> 32.dp
      End -> 0.dp
    }

  fun color() =
    when (this) {
      Start -> colorCaptureMode
      End -> colorDetectMode
    }

  fun strRes() =
    when (this) {
      Start -> Res.string.label_mode_capture
      End -> Res.string.label_mode_detect
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SlimSwitcher(
  anchor: SwitchAnchor,
  updateAnchor: (SwitchAnchor) -> Unit,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val size = remember { 28.dp }
  val width = remember { 64.dp }
  val density = LocalDensity.current

  val anchors =
    with(density) {
      DraggableAnchors {
        SwitchAnchor.Start at 0.dp.toPx()
        SwitchAnchor.End at (width - size).toPx()
      }
    }

  val scope = rememberCoroutineScope()
  val state =
    remember {
      AnchoredDraggableState(
        initialValue = anchor,
        anchors = anchors,
        positionalThreshold = { distance: Float -> distance * 0.5f },
        velocityThreshold = { with(density) { 72.dp.toPx() } },
        snapAnimationSpec = tween(),
        decayAnimationSpec = exponentialDecay(),
      )
    }

  LaunchedEffect(anchor) {
    state.animateTo(anchor)
  }

  val onClick = {
    val newAnchor = state.currentValue.opposite()
    updateAnchor(newAnchor)
    scope.launch {
      state.animateTo(newAnchor)
    }
  }

  val shape = MaterialTheme.shapes.extraSmall
  Box(
    modifier =
      modifier
        .height(size)
        .width(width)
        .clip(shape)
        .border(
          2.dp,
          if (enabled) state.currentValue.color() else MaterialTheme.colorScheme.outline,
          shape,
        ).background(MaterialTheme.colorScheme.surfaceContainerHighest),
  ) {
    Text(
      text = stringResource(state.currentValue.strRes()),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier =
        Modifier
          .padding(4.dp)
          .align(state.currentValue.textAlign())
          .clickable(enabled = enabled) {
            onClick()
          },
    )
    Box(
      Modifier
        .offset {
          IntOffset(x = state.requireOffset().roundToInt(), y = 0)
        }.anchoredDraggable(
          state = state,
          orientation = Orientation.Horizontal,
          enabled = enabled,
          reverseDirection = false,
        ).size(size)
        .clip(shape)
        .background(
          if (enabled) state.currentValue.color() else MaterialTheme.colorScheme.outline,
          shape,
        ).clickable(enabled = enabled) {
          onClick()
        },
    )
  }
}
