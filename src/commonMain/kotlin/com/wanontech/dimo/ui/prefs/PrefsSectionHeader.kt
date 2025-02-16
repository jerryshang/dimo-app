package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.ui.theme.Spacings

@Composable
fun PrefsSectionHeader(
  text: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.padding(vertical = Spacings.spacing03),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Start,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
    )
  }
}
