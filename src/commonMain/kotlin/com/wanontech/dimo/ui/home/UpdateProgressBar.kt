package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.LocalReleaseState
import com.wanontech.dimo.update.ReleaseProgress
import dev.tireless.meh.theme.MehTheme

@Composable
fun UpdateProgressBar(modifier: Modifier = Modifier) {
  val release = LocalReleaseState.current
  val progressFraction =
    when (val progress = release.progress) {
      ReleaseProgress.Ready -> 0f
      is ReleaseProgress.Downloading -> progress.fraction.coerceIn(0f, 1f)
      ReleaseProgress.Downloaded -> 1f
      else -> null
    }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(2.dp)
        .background(MehTheme.colors.borderSubtle00),
  ) {
    progressFraction?.let { fraction ->
      Box(
        modifier =
          Modifier
            .fillMaxWidth(fraction)
            .height(2.dp)
            .background(MehTheme.colors.supportInfo),
      )
    }
  }
}
