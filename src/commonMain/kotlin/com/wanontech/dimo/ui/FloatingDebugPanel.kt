package com.wanontech.dimo.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.json
import com.wanontech.dimo.module.MockMode
import com.wanontech.dimo.module.ModuleExt
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Spacings
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString8
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll
import compose.icons.tablericons.Cloud
import compose.icons.tablericons.CloudOff
import compose.icons.tablericons.Message
import compose.icons.tablericons.Receipt
import compose.icons.tablericons.ReceiptOff
import compose.icons.tablericons.Wifi
import kotlinx.datetime.Clock.System.now
import kotlinx.serialization.encodeToString

@Composable
fun FloatingDebugPanel(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  val boardConfig = LocalBoardConfig.current
  val updateBoardConfig = LocalUpdateBoardConfig.current

  val actions = LocalActions.current
  Row(
    modifier =
      modifier
        .padding(Spacings.spacing03)
        .background(
          color = Colors.bar,
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Color.White,
          shape = MaterialTheme.shapes.extraSmall,
        ),
  ) {
    IconButton(
      onClick = { actions.vacuumData() },
    ) {
      Icon(
        imageVector = TablerIcons.ClearAll,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.inverseOnSurface,
      )
    }
    IconButton(
      onClick = { actions.sendHex("ffeeddccbbaa") },
    ) {
      Icon(
        imageVector = TablerIcons.Message,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.inverseOnSurface,
      )
    }

    IconButton(
      onClick = {
        updateBoardConfig(
          boardConfig.copy(
            mockMode =
              if (boardConfig.mockMode == MockMode.Disabled) {
                MockMode.Demonstration
              } else {
                MockMode.Disabled
              },
          ),
        )
      },
      modifier =
        Modifier.background(
          color = if (boardConfig.mockMode == MockMode.Disabled) Color.Unspecified else Colors.background,
          shape = RectangleShape,
        ),
    ) {
      Crossfade(targetState = boardConfig.mockMode) { mode ->
        if (mode == MockMode.Disabled) {
          Icon(
            imageVector = TablerIcons.ReceiptOff,
            contentDescription = null,
            tint = Colors.disabled,
          )
        } else {
          Icon(
            imageVector = TablerIcons.Receipt,
            contentDescription = null,
            tint = Colors.active,
          )
        }
      }
    }

    IconButton(
      onClick = {
        updatePrefs(prefs.copy(cloud = prefs.cloud.copy(uploadEnabled = !prefs.cloud.uploadEnabled)))
      },
      modifier = Modifier,
    ) {
      Crossfade(targetState = prefs.cloud.uploadEnabled) { enabled ->
        if (enabled) {
          Icon(
            imageVector = TablerIcons.Cloud,
            contentDescription = null,
            tint = Color.Black,
          )
        } else {
          Icon(
            imageVector = TablerIcons.CloudOff,
            contentDescription = null,
            tint = Color.Black,
          )
        }
      }
    }

    IconButton(
      onClick = {
        actions.saveMetric(
          Metric(
            id = id(),
            missionId = dummyUuid,
            t = now(),
            latitude = Float.NaN,
            longitude = Float.NaN,
            altitude = Float.NaN,
            olc = dummyOlcString8,
            ein = dummyEin,
            ssi = Float.NaN,
            moduleExt =
              json.encodeToString(
                ModuleExt(
                  type = ModuleType.Mock,
                  earfcn = 1650,
                  ssi = Float.NaN,
                ),
              ),
          ),
        )
      },
    ) {
      Icon(
        imageVector = TablerIcons.Wifi,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.inverseOnSurface,
      )
    }
  }
}
