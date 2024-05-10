package com.wanontech.dimo.ui.metric

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import compose.icons.TablerIcons
import compose.icons.tablericons.AntennaBars1
import compose.icons.tablericons.AntennaBars2
import compose.icons.tablericons.AntennaBars3
import compose.icons.tablericons.AntennaBars4
import compose.icons.tablericons.AntennaBars5

@Composable
fun TrackingMetricRow(
  metric: Metric,
  onClicked: (Metric) -> Unit,
  modifier: Modifier = Modifier,
) {
  val alpha = remember { Animatable(1f) }
  LaunchedEffect(Unit) {
    alpha.animateTo(
      targetValue = 0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 300, delayMillis = 1000),
          repeatMode = RepeatMode.Restart,
        ),
    )
  }
  Row(
    modifier = modifier.padding(8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = metric.ein,
      style = MaterialTheme.typography.titleLarge,
      fontFamily = FontFamily.SansSerif,
    )
    Icon(
      imageVector = metric.si.visualIcon(),
      contentDescription = null,
      modifier =
        Modifier.size(36.dp)
          .graphicsLayer(alpha = alpha.value),
    )
  }
}

fun Int.visualIcon() =
  when (this) {
    in 1..40 -> TablerIcons.AntennaBars2
    in 41..70 -> TablerIcons.AntennaBars3
    in 71..90 -> TablerIcons.AntennaBars4
    in 91..Int.MAX_VALUE -> TablerIcons.AntennaBars5
    else -> TablerIcons.AntennaBars1
  }
