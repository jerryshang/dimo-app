package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.ui.colorTileBackground
import com.wanontech.dimo.ui.toAlpha
import com.wanontech.helper.log
import compose.icons.TablerIcons
import compose.icons.tablericons.Qrcode
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.seconds

@Composable
fun TrackingMetricRow(
  metric: Metric,
  onClicked: (Metric) -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = if (Clock.System.now() - metric.t > 5.seconds) 0f else metric.si.toFloat()
  log("TrackingMetricRow", "si: $progress")
  Row(
    modifier = modifier.padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1.0f)) {
      Text(
        text = metric.ein,
        style = MaterialTheme.typography.titleLarge,
        fontFamily = FontFamily.SansSerif,
      )
      LinearProgressIndicator(
        progress = { progress / 100.0f },
        color = colorTileBackground.copy(alpha = metric.si.toAlpha()),
        modifier =
          Modifier.height(16.dp),
      )
    }
    IconButton(
      enabled = false,
      onClick = {},
    ) {
      Icon(
        imageVector = TablerIcons.Qrcode,
        contentDescription = null,
      )
    }
  }
}
