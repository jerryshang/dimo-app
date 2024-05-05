package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Metric
import com.wanontech.helper.position
import com.wanontech.helper.validateGps
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
actual fun MetricItemContent(
  metric: Metric,
  modifier: Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Center,
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
      Text(text = metric.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.toString())
    }
    if (validateGps(metric.latitude, metric.longitude)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text = position(metric.latitude, metric.longitude, metric.altitude))
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
      Text(text = metric.ein)
    }
    if (metric.signalLevel != null && metric.signalLevel > 0) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text = metric.signalLevel.toString())
      }
    }
  }
}
