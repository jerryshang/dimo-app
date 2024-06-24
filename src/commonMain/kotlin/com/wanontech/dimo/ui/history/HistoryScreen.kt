package com.wanontech.dimo.ui.history

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.aria_back
import compose.icons.TablerIcons
import compose.icons.tablericons.ChevronLeft
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoryScreen(
  vm: HistoryViewModel,
  back: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row {
    IconButton(
      onClick = { back() },
    ) {
      Icon(
        imageVector = TablerIcons.ChevronLeft,
        contentDescription = stringResource(Res.string.aria_back),
        modifier = Modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.onPrimary,
      )
    }
    Text(text = "history", style = MaterialTheme.typography.displayMedium)
  }
}
