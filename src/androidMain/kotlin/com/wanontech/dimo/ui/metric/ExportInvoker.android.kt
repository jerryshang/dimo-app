package com.wanontech.dimo.ui.metric

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.datetimePattern
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.ui.history.HistoryViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Download
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter

fun recordHeader(): String = "时间,IMSI,经度,纬度,强度"

fun Metric.recordLine(): String =
  listOf(
    "\t" +
      DateTimeFormatter
        .ofPattern(datetimePattern)
        .format(t.toLocalDateTime(TimeZone.currentSystemDefault()).toJavaLocalDateTime()),
    "\t" + ein,
    if (longitude.isNaN()) "" else longitude.toString(),
    if (latitude.isNaN()) "" else latitude.toString(),
    if (ssi > 0) ssi else "",
  ).joinToString(",")

@Composable
actual fun ExportInvoker(
  vm: HistoryViewModel,
  modifier: Modifier,
) {
  val ctx = LocalContext.current
  val scope = rememberCoroutineScope()
  val launcher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/comma-separated-values")) {
      it?.let { uri ->
        scope.launch {
          withContext(Dispatchers.IO) {
            val os = ctx.contentResolver?.openOutputStream(uri)
            try {
              os
                ?.bufferedWriter()
                ?.append(recordHeader())
                ?.append("\n")
                ?.apply {
                  vm.metricsStreamByCriteria.collectLatest { metrics ->
                    metrics.forEach { metric ->
                      append(metric.recordLine()).append("\n")
                    }
                  }
                }?.flush()
            } catch (e: Exception) {
              Log.e("csv export", e.stackTraceToString())
            } finally {
              os?.close()
            }
          }
        }
      }
    }

  // export current mission
  IconButton(
    onClick = {
      launcher.launch("dimo-export.csv")
    },
    modifier =
      Modifier
        .padding(end = 12.dp)
        .requiredSize(24.dp),
  ) {
    Icon(
      imageVector = TablerIcons.Download,
      contentDescription = null,
      modifier = Modifier.size(24.dp),
      tint = MaterialTheme.colorScheme.onSurface,
    )
  }
}
