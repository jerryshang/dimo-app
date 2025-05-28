package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.DuplexMode
import com.wanontech.dimo.board.bandsCmCb
import com.wanontech.dimo.board.bandsCuCt
import com.wanontech.dimo.domain.BandFrameOffset
import com.wanontech.dimo.jsonSerde
import com.wanontech.dimo.readJsonFile
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_load_frame_offset_preset
import com.wanontech.dimo.resources.title_choose_frame_offset_preset
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import dev.tireless.meh.Button
import dev.tireless.meh.ButtonType
import dev.tireless.meh.FormModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.Input
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Radio
import dev.tireless.meh.RadioLayout
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.sizeModalFit
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun FrameOffsetsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val frameOffsets = prefs.frameOffsets
  var presetsVisible by remember { mutableStateOf(false) }

  FrameOffsetPresetsModal(
    visible = presetsVisible,
    updateVisible = { presetsVisible = it },
  )

  Column(
    modifier = modifier.verticalScroll(rememberScrollState(0)),
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Button(
        text = stringResource(Res.string.label_load_frame_offset_preset),
        onClick = {
          presetsVisible = true
        },
        buttonType = ButtonType.Ghost,
      )
      MonoIconButton(
        onClick = {
          updatePrefs(prefs.copy(frameOffsets = emptyMap()))
        },
        icon = "clean",
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
    }

    val tddBands =
      (bandsCmCb + bandsCuCt)
        .filter { it.mode == DuplexMode.TDD }
        .sortedWith(compareBy({ it.generation }, { it.name }))
        .map { BandFrameOffset(it, frameOffsets[it] ?: 0) }

    for (bfo in tddBands.chunked(2).map { it.toList() }) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02),
      ) {
        bfo.forEach { bandOffset ->
          Input(
            value = bandOffset.offset.toString(),
            onValueChange = { value ->
              updatePrefs(
                prefs.copy(
                  frameOffsets =
                    prefs.frameOffsets.mapValues {
                      if (it.key == bandOffset.band) {
                        value.toIntOrNull() ?: 0
                      } else {
                        it.value
                      }
                    },
                ),
              )
            },
            label = bandOffset.band.name,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1.0f),
          )
        }
      }
    }
  }
}

@Composable
fun FrameOffsetPresetsModal(
  visible: Boolean,
  updateVisible: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val scope = rememberCoroutineScope()
  var presets: Map<String, Map<Band, Int>> by remember { mutableStateOf(emptyMap()) }
  LaunchedEffect(Unit) {
    scope.launch {
      presets =
        jsonSerde.decodeFromString<Map<String, Map<Band, Int>>>(readJsonFile("frame_offset_presets"))
    }
  }
  var preset by remember { mutableStateOf("") }

  FormModal(
    visible = visible,
    title = stringResource(Res.string.title_choose_frame_offset_preset),
    onDismiss = {
      updateVisible(false)
    },
    onConfirm = {
      updateVisible(false)
      presets[preset]?.let {
        updatePrefs(prefs.copy(frameOffsets = it))
      }
    },
    modifier = modifier.width(sizeModalFit),
    scroll = false,
  ) {
    Radio(
      value = presets.keys.indexOf(preset),
      values = presets.keys.toList(),
      onValueChange = { preset = presets.keys.toList()[it] },
      layout = RadioLayout.Vertical,
      modifier = Modifier.padding(horizontal = MehTheme.spacing.spacing05),
    )
  }
}
