package com.wanontech.dimo.ui.metric

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import com.wanontech.dimo.domain.Target

@Composable
@Preview
fun TargetEditPreview() {
  TargetEdit(target = Target.dummy, {}, {}, true)
}
