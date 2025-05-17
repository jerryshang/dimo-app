package com.wanontech.dimo.ui.gamma

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.LocalUpdateUiState

@Composable
fun PrefsModal(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val updateUi = LocalUpdateUiState.current
}
