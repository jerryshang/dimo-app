package com.wanontech.dimo.ui.prefs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.UserPreferences

@Composable
expect fun MapPrefsEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
)
