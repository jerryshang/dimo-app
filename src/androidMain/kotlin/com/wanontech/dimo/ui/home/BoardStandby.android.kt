package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_no_module
import com.wanontech.dimo.ui.theme.Colors
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun BoardStandby(modifier: Modifier) {
  Text(
    text = stringResource(Res.string.prompt_no_module),
    color = Colors.Dark.disabled,
    modifier = Modifier.width(120.dp),
  )
}
