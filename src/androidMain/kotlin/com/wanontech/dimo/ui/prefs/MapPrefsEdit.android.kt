package com.wanontech.dimo.ui.prefs

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import com.amap.api.maps.offlinemap.OfflineMapActivity
import com.wanontech.dimo.DEFAULT_ZOOM_LEVEL
import com.wanontech.dimo.defaults
import com.wanontech.dimo.geo.GridType
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_grid_type
import com.wanontech.dimo.resources.label_prefs_map_center
import com.wanontech.dimo.resources.label_prefs_map_center_lat
import com.wanontech.dimo.resources.label_prefs_map_center_lng
import com.wanontech.dimo.resources.label_prefs_map_download
import com.wanontech.dimo.resources.label_prefs_map_offline
import com.wanontech.dimo.resources.label_prefs_map_zoom
import com.wanontech.dimo.resources.prompt_prefs_map_center
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import dev.tireless.meh.FormLabel
import dev.tireless.meh.GapSize
import dev.tireless.meh.Input
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Radio
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography.body01
import org.jetbrains.compose.resources.stringResource
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
actual fun MapPrefsEdit(modifier: Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val context = LocalContext.current
  Column(
    modifier = modifier.verticalScroll(rememberScrollState(0)),
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
    ) {
      FormLabel(text = stringResource(Res.string.label_prefs_map_offline))

      Spacer(Modifier.size(Spacing.spacing03))

      Text(
        text = stringResource(Res.string.label_prefs_map_download),
        style = body01,
        color = MehTheme.colors.linkPrimary,
        modifier =
          Modifier.clickable {
            val intent = Intent(context, OfflineMapActivity::class.java)
            context.startActivity(intent)
          },
      )
    }

    var zoom by remember(prefs.map.zoom) {
      mutableStateOf(
        prefs.map.zoom.toString(),
      )
    }

    Column {
      FormLabel(text = stringResource(Res.string.label_prefs_map_zoom))
      Spacer(Modifier.size(Spacing.spacing03))

      Row {
        Input(
          value = zoom,
          onValueChange = {
            zoom = it
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1.0f),
        )
        MonoIconButton(
          onClick = {
            updatePrefs(
              prefs.copy(
                map =
                  prefs.map.copy(
                    zoom = zoom.toFloatOrNull() ?: DEFAULT_ZOOM_LEVEL,
                  ),
              ),
            )
          },
          icon = "save",
          enabled = zoom.isNotBlank(),
          iconSize = IconSize.Expressive,
          size = ControlSize.Medium,
          gap = GapSize.Compact,
          color = MehTheme.colors.iconPrimary,
          modifier = Modifier,
        )
      }
    }

    var lat by remember(prefs.map.lastLocation.latitude) {
      mutableStateOf(
        prefs.map.lastLocation.latitude
          .toString(),
      )
    }
    var lng by remember(prefs.map.lastLocation.longitude) {
      mutableStateOf(
        prefs.map.lastLocation.longitude
          .toString(),
      )
    }
    Column {
      FormLabel(text = stringResource(Res.string.label_prefs_map_center))
      Spacer(Modifier.size(Spacing.spacing03))

      Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
      ) {
        Input(
          value = lat,
          onValueChange = { lat = it },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          label = stringResource(Res.string.label_prefs_map_center_lat),
          modifier = Modifier.weight(1.0f),
        )
        Spacer(Modifier.size(Spacing.spacing03))
        Input(
          value = lng,
          onValueChange = { lng = it },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          label = stringResource(Res.string.label_prefs_map_center_lng),
          modifier = Modifier.weight(1.0f),
        )
        MonoIconButton(
          onClick = {
            updatePrefs(
              prefs.copy(
                map =
                  prefs.map.copy(
                    lastLocation =
                      prefs.map.lastLocation.copy(
                        latitude = lat.toFloatOrNull() ?: Float.NaN,
                        longitude = lng.toFloatOrNull() ?: Float.NaN,
                      ),
                  ),
              ),
            )
          },
          icon = "save",
          enabled = lat.isNotBlank() && lng.isNotBlank(),
          iconSize = IconSize.Expressive,
          size = ControlSize.Medium,
          gap = GapSize.Compact,
          color = MehTheme.colors.iconPrimary,
          modifier = Modifier,
        )
      }

      Spacer(Modifier.size(Spacing.spacing03))
      FormLabel(
        text = stringResource(Res.string.prompt_prefs_map_center),
      )
    }

    if (defaults.featExperimental) {
      Radio(
        value = GridType.entries.indexOf(prefs.map.gridType),
        onValueChange = { updatePrefs(prefs.copy(map = prefs.map.copy(gridType = GridType.entries[it]))) },
        values = GridType.entries.map { stringResource(it.stringRes()) },
        label = stringResource(Res.string.label_prefs_grid_type),
      )
    }

    Spacer(MehTheme.outline then Modifier.size(MehTheme.spacing.spacing09))
  }
}
