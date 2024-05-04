package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bottomSeparator
import com.wanontech.dimo.domain.Metric
import com.wanontech.helper.position
import com.wanontech.helper.validateGps
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun MetricItem(
  metric: Metric,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  Column(
    modifier =
      modifier.fillMaxWidth()
        .requiredHeight(if (compact) 120.dp else 60.dp)
        .bottomSeparator()
        .padding(6.dp),
    verticalArrangement = Arrangement.Center,
  ) {
    if (compact) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text = metric.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.toString())
      }
      if (validateGps(metric.latitude, metric.longitude)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
          Text(text = position(metric.latitude, metric.longitude, metric.altitude))
        }
      }
    } else {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text = metric.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.toString())
        Spacer(Modifier.weight(1.0f))
        if (validateGps(metric.latitude, metric.longitude)) {
          Text(text = position(metric.latitude, metric.longitude, metric.altitude))
        }
      }
    }
    if (compact) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text = metric.ein)
      }
      if (metric.signalLevel != null && metric.signalLevel > 0) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
          Text(text = metric.signalLevel.toString())
        }
      }
    } else {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text = metric.ein)
        Spacer(Modifier.weight(1.0f))
        if (metric.signalLevel != null && metric.signalLevel > 0) {
          Text(text = metric.signalLevel.toString())
        }
      }
    }
  }
}
