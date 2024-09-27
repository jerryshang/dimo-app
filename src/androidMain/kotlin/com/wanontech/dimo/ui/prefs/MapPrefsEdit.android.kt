package com.wanontech.dimo.ui.prefs

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.amap.api.maps.offlinemap.OfflineMapActivity
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_map
import com.wanontech.dimo.resources.label_prefs_map_download
import com.wanontech.dimo.resources.label_prefs_map_offline
import com.wanontech.dimo.ui.theme.Sizes
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun MapPrefsEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier,
) {
  val context = LocalContext.current
  Column(
    modifier = modifier.semantics { contentDescription = "map" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    PrefsSectionHeader(text = stringResource(Res.string.label_prefs_map))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      PrefLabel(text = stringResource(Res.string.label_prefs_map_offline))
      TextButton(onClick = {
        val intent = Intent(context, OfflineMapActivity::class.java)
        context.startActivity(intent)
      }) {
        Text(text = stringResource(Res.string.label_prefs_map_download))
      }
    }
  }
}
