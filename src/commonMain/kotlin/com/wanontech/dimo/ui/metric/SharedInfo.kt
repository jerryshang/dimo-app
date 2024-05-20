package com.wanontech.dimo.ui.metric

import kotlinx.serialization.Serializable

@Serializable
data class SharedInfo(val imsi: String, val band: Int, val earfcn: Int)
