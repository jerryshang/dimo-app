package com.wanontech.dimo.ui.alpha

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.BandConfig

@Composable
@Preview
fun BandConfigInputPreview() {
  BandConfigInput(BandConfig(Band.B1, 100, null), {})
}
