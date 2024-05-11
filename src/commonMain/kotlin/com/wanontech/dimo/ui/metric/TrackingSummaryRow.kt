package com.wanontech.dimo.ui.metric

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
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.helper.fmt
import com.wanontech.helper.position
import com.wanontech.helper.validateGps
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun TrackingSummaryRow(
  summary: EinSummary,
  onClicked: (EinSummary) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Center,
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
      Text(
        text = summary.lastLocation.t.toLocalDateTime(TimeZone.currentSystemDefault()).time.fmt(),
        style = MaterialTheme.typography.bodyMedium,
      )
    }
    if (validateGps(summary.lastLocation.latitude, summary.lastLocation.longitude)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(
          text = position(summary.lastLocation.latitude, summary.lastLocation.longitude, summary.lastLocation.altitude),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
      Text(text = summary.ein)
      if (summary.avgSi > 0) {
        Spacer(modifier = Modifier.weight(1.0f))
        Text(text = summary.avgSi.toString(), Modifier.padding(horizontal = 4.dp))
      }
    }
  }
}
