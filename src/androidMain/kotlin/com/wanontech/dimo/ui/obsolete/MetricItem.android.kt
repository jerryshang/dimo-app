package com.wanontech.dimo.ui.obsolete

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.ModuleExt
import com.wanontech.helper.fmt
import com.wanontech.helper.id
import com.wanontech.helper.position
import com.wanontech.helper.validateGps
import kotlinx.datetime.Clock.System.now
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
      Text(
        text = metric.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.fmt(),
        style = MaterialTheme.typography.bodyMedium,
      )
    }
    if (validateGps(metric.latitude, metric.longitude)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(
          text = position(metric.latitude, metric.longitude, metric.altitude),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
      Text(text = metric.ein)
      if (metric.si > 0) {
        Spacer(modifier = Modifier.weight(1.0f))
        Text(text = metric.si.toString(), Modifier.padding(horizontal = 4.dp))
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

@Preview
@Composable
fun MetricItemPreview() {
  MetricItem(Metric(id = id(), t = now(), ein = "460111234567890"), {})
}
