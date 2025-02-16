package com.wanontech.dimo.ui.prefs

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.amap.api.maps.offlinemap.OfflineMapActivity
import com.wanontech.dimo.DEFAULT_ZOOM_LEVEL
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.defaults
import com.wanontech.dimo.geo.GridType
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_grid_type
import com.wanontech.dimo.resources.label_prefs_map
import com.wanontech.dimo.resources.label_prefs_map_center
import com.wanontech.dimo.resources.label_prefs_map_center_lat
import com.wanontech.dimo.resources.label_prefs_map_center_lng
import com.wanontech.dimo.resources.label_prefs_map_download
import com.wanontech.dimo.resources.label_prefs_map_offline
import com.wanontech.dimo.resources.label_prefs_map_type
import com.wanontech.dimo.resources.label_prefs_map_zoom
import com.wanontech.dimo.resources.prompt_prefs_map_center
import com.wanontech.dimo.resources.prompt_prefs_map_type
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.DeviceFloppy
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun MapPrefsEdit(
//  prefs: UserPreferences,
//  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val context = LocalContext.current
  Column(
    modifier = modifier.semantics { contentDescription = "map" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_map))
    }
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

    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_map_type))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
          UserPreferences.MapType.entries.forEachIndexed { index, item ->
            SegmentedButton(
              selected = prefs.map.type == item,
              onClick = { updatePrefs(prefs.copy(map = prefs.map.copy(type = item))) },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = UserPreferences.MapType.entries.size,
                  baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                ),
              modifier = Modifier.width(100.dp),
            ) {
              Text(text = stringResource(item.stringRes()))
            }
          }
        }
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_map_type),
      )
    }

    var zoom by remember(prefs.map.zoom) {
      mutableStateOf(
        prefs.map.zoom.toString(),
      )
    }
    Row(
      modifier = modifier,
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      PrefLabel(
        text = stringResource(Res.string.label_prefs_map_zoom),
      )
      SlimTextField(
        value = zoom,
        onValueChange = {
          zoom = it
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
      )
      IconButton(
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
        modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
        enabled = zoom.isNotBlank(),
      ) {
        Icon(
          imageVector = TablerIcons.DeviceFloppy,
          contentDescription = null,
          modifier = Modifier.size(24.dp),
          tint = MaterialTheme.colorScheme.onSurface,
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
      Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_map_center),
        )
        Text(text = stringResource(Res.string.label_prefs_map_center_lat))
        SlimTextField(
          value = lat,
          onValueChange = { lat = it },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
        )
        Text(text = stringResource(Res.string.label_prefs_map_center_lng))
        SlimTextField(
          value = lng,
          onValueChange = { lng = it },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
        )
        IconButton(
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
          modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
          enabled = lat.isNotBlank() && lng.isNotBlank(),
        ) {
          Icon(
            imageVector = TablerIcons.DeviceFloppy,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_map_center),
      )
    }

    if (defaults.featExperimental) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          PrefLabel(text = stringResource(Res.string.label_prefs_grid_type))
          SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
            GridType.entries.forEachIndexed { index, item ->
              SegmentedButton(
                selected = prefs.map.gridType == item,
                onClick = { updatePrefs(prefs.copy(map = prefs.map.copy(gridType = item))) },
                shape =
                  SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = GridType.entries.size,
                    baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                  ),
                modifier = Modifier.width(100.dp),
              ) {
                Text(text = stringResource(item.stringRes()))
              }
            }
          }
        }
      }
    }
  }
}
