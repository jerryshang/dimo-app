package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.ModuleExt
import com.wanontech.helper.position
import com.wanontech.helper.validateGps
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json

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
      Spacer(Modifier.weight(1.0f))
      if (validateGps(metric.latitude, metric.longitude)) {
        Text(text = position(metric.latitude, metric.longitude, metric.altitude))
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
      Text(text = metric.ein)
      Spacer(Modifier.weight(1.0f))
      if (metric.signalLevel != null && metric.signalLevel > 0) {
        Text(text = metric.signalLevel.toString())
        Text(
          metric.moduleExt
            ?.let { Json.decodeFromString<ModuleExt>(it) }
            ?.let { "@${it.earfcn}/${Band.byEarfcn(it.earfcn).note}" }
            ?: "",
        )
      }
    }
  }
}
