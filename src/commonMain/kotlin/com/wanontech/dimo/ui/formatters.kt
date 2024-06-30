package com.wanontech.dimo.ui

fun Int.positiveOrEmpty() = if (this > 0) toString() else ""

fun Int.gtZeroOrEmpty() = if (this >= 0) toString() else ""
