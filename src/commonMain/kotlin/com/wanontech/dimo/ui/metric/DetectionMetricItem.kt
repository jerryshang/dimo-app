package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.ModuleExt
import com.wanontech.dimo.ui.toAlpha
import compose.icons.TablerIcons
import compose.icons.tablericons.Qrcode
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

@Composable
fun DetectionMetricItem(
  metric: Metric,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = if (Clock.System.now() - metric.t > 5.seconds) 0f else metric.si.toFloat()
  val showDialog = remember { MutableTransitionState(false) }

  val sharedInfo =
    metric.moduleExt?.let { ext ->
      val earfcn = Json.decodeFromString<ModuleExt>(ext).earfcn
      SharedInfo(metric.ein, Band.byEarfcn(earfcn).code, earfcn)
    }

  Row(
    modifier = modifier.padding(horizontal = 4.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1.0f).clickable { onClick() }) {
      Text(
        text = metric.ein,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.SansSerif,
        color = MaterialTheme.colorScheme.onSurface,
      )
      LinearProgressIndicator(
        progress = { progress / 100.0f },
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = metric.si.toAlpha()),
        modifier =
          Modifier.height(16.dp),
      )
    }
    Column(modifier = Modifier.requiredWidth(24.dp)) {
      Text(
        text = if (metric.si > 0) metric.si.toString() else "",
        style = MaterialTheme.typography.labelMedium,
        fontFamily = FontFamily.SansSerif,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    IconButton(
      onClick = {
        showDialog.targetState = true
      },
    ) {
      Icon(
        imageVector = TablerIcons.Qrcode,
        contentDescription = null,
      )
    }

    AnimatedVisibility(showDialog) {
      Dialog(
        onDismissRequest = {
          showDialog.targetState = false
        },
        properties =
          DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
          ),
      ) {
        Surface(
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.requiredSize(240.dp, 320.dp),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(text = metric.ein, style = MaterialTheme.typography.titleLarge)
            sharedInfo?.let {
              Text(
                text = "B${it.band} ${it.earfcn}",
                style = MaterialTheme.typography.titleMedium,
              )
              Image(
                painter =
                  rememberQrCodePainter(
                    data = Json.encodeToString(sharedInfo),
                  ),
                contentDescription = null,
                modifier = Modifier.size(200.dp).padding(8.dp),
              )
            } ?: Text(
              text = "No extra info",
              style = MaterialTheme.typography.titleSmall,
            )
          }
        }
      }
    }
  }
}
