package com.wanontech.dimo.ui.alpha

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.module.alpha.ChinaOperator

@Composable
@Preview
fun BandConfigInputPreview() {
  BandConfigInput(BandConfig(Band.B1, 100, null), {}, operator = ChinaOperator.ChinaTelecom)
}

@Composable
@Preview
fun BandConfigInputWithOffsetPreview() {
  BandConfigInput(BandConfig(Band.B1, 100, 70_000), {}, operator = ChinaOperator.ChinaMobileAndBroadnet)
}
