package com.wanontech.dimo.ui.gamma

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.gamma.CellConfig
import com.wanontech.dimo.board.gamma.CellSlot
import com.wanontech.dimo.board.gamma.trm.StopFreqScanCmd
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.domain.BoardGamma.CellOption
import com.wanontech.dimo.domain.arfcnsToCellOptions
import com.wanontech.dimo.domain.toCandidateConfigs
import com.wanontech.dimo.domain.toCellOptions
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_gamma_cfg_arfcn
import com.wanontech.dimo.resources.label_gamma_cfg_cell
import com.wanontech.dimo.resources.label_gamma_cfg_pci
import com.wanontech.dimo.resources.label_gamma_current_preset
import com.wanontech.dimo.resources.label_gamma_scan_band
import com.wanontech.dimo.resources.prompt_gamma_arfcn_cfg
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateBoard
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.FormLabel
import dev.tireless.meh.FormModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.Input
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Radio
import dev.tireless.meh.RadioLayout
import dev.tireless.meh.Text
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.LocalOutline
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.sizeModalFit
import dev.tireless.meh.theme.sizeModalWide
import org.jetbrains.compose.resources.stringResource
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun ConfigModal(
  board: BoardGamma,
  modifier: Modifier = Modifier,
) {
  val updateBoard = LocalUpdateBoard.current
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val updateUi = LocalUpdateUiState.current
  val eventsHolder = LocalEventsHolder.current
  val enqueue = LocalEnqueue.current

  var snapshotConfig by remember(prefs.gammaPrefs.candidateConfigs) {
    mutableStateOf(prefs.gammaPrefs.candidateConfigs.toCellOptions())
  }
  var presetsVisible by remember { mutableStateOf(false) }
  var presetName by remember { mutableStateOf("") }

  FormModal(
    visible = true,
    title = stringResource(Res.string.title_config),
    onDismiss = { updateUi(Modal.None) },
    onConfirm = {
      updateUi(Modal.None)
      updateBoard(board.copy(candidateConfigs = snapshotConfig.toCandidateConfigs()))
      updatePrefs(prefs.copy(gammaPrefs = prefs.gammaPrefs.copy(candidateConfigs = snapshotConfig.toCandidateConfigs())))
    },
    modifier = modifier.width(sizeModalWide),
    label = stringResource(Res.string.prompt_gamma_arfcn_cfg),
  ) {
    PresetsModal(
      visible = presetsVisible,
      updateVisible = { presetsVisible = it },
      preset = prefs.arfcnPresets.keys.first(),
      updatePreset = {
        prefs.arfcnPresets[it].let { preset ->
          snapshotConfig = preset?.arfcnsToCellOptions() ?: emptyList()
          presetName = it
        }
      },
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = stringResource(Res.string.label_gamma_current_preset, presetName),
        style = MehTheme.typography.label02,
      )
      Spacer(Modifier.weight(1f))
      if (!board.scanning) {
        MonoIconButton(
          enabled = board.active && board.rfStatus != RfStatus.On,
          onClick = {
            snapshotConfig = CellSlot.entries.map { CellOption.unspecified }
            updateBoard(board.copy(scanning = true))
          },
          icon = "scan--alt",
          color = MehTheme.colors.buttonPrimary,
          gap = GapSize.Compact,
        )
        MonoIconButton(
          onClick = {
            presetsVisible = true
          },
          icon = "row",
          color = MehTheme.colors.buttonPrimary,
          gap = GapSize.Compact,
        )
        MonoIconButton(
          onClick = {
            presetName = ""
            snapshotConfig = CellSlot.entries.map { CellOption.unspecified }
          },
          icon = "clean",
          color = MehTheme.colors.buttonSecondary,
          gap = GapSize.Compact,
        )
      }
    }

    if (board.scanning) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = stringResource(Res.string.label_gamma_scan_band, board.scanState.band.note),
          style = MehTheme.typography.label02,
        )
        MonoIconButton(
          enabled = board.active && board.rfStatus != RfStatus.On,
          onClick = {
            enqueue(StopFreqScanCmd())
          },
          icon = "scan--disabled",
          color = MehTheme.colors.buttonDangerPrimary,
          gap = GapSize.Compact,
        )
      }
    } else {
      CellSlot.entries.forEach { slot ->
        val cellId = slot.index
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(MehTheme.spacing.spacing02),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text =
                stringResource(Res.string.label_gamma_cfg_cell) + " ${cellId + 1}: " +
                  slot.bands.joinToString("/") { it.note },
              style = MehTheme.typography.label02,
            )
            Spacer(Modifier.weight(1f))
            MonoIconButton(
              onClick = {
                snapshotConfig =
                  snapshotConfig.toMutableList().apply {
                    this[cellId] =
                      this[cellId].copy(
                        configs = this[cellId].configs + CellConfig(),
                      )
                  }
              },
              icon = "add",
              color = MehTheme.colors.buttonPrimary,
            )
          }
          val cellCfg = snapshotConfig[cellId]
          Row(modifier = LocalOutline.current then Modifier.fillMaxWidth()) {
            FormLabel(
              text = stringResource(Res.string.label_gamma_cfg_arfcn),
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.size(Spacing.spacing04))
            FormLabel(
              text = stringResource(Res.string.label_gamma_cfg_pci),
              modifier = Modifier.width(80.dp),
            )
            Spacer(Modifier.width(IconSize.Small.dp + MehTheme.spacing.spacing05 * 2))
          }

          cellCfg.configs.forEachIndexed { index, channel ->
            CellConfigRow(
              cellConfig = channel,
//              removeEnabled = cellCfg.configs.size > 1,
              onRemove = {
                snapshotConfig =
                  snapshotConfig.toMutableList().apply {
                    this[cellId] =
                      this[cellId].copy(
                        configs =
                          this[cellId].configs.toMutableList().apply {
                            removeAt(index)
                          },
                      )
                  }
              },
              onArfcnChange = {
                snapshotConfig =
                  snapshotConfig.toMutableList().apply {
                    this[cellId] =
                      this[cellId].copy(
                        configs =
                          this[cellId].configs.toMutableList().apply {
                            this[index] = this[index].copy(arfcn = it)
                          },
                      )
                  }
              },
              onPciChange = {
                snapshotConfig =
                  snapshotConfig.toMutableList().apply {
                    this[cellId] =
                      this[cellId].copy(
                        configs =
                          this[cellId].configs.toMutableList().apply {
                            this[index] = this[index].copy(pci = it)
                          },
                      )
                  }
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun PresetsModal(
  visible: Boolean,
  updateVisible: (Boolean) -> Unit,
  preset: String,
  updatePreset: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val presets =
    LocalPrefs.current.arfcnPresets.keys
      .toList()
  var snapshotPreset by remember(preset) { mutableStateOf(preset) }
  FormModal(
    visible = visible,
    title = "选择预设配置",
    onDismiss = {
      updateVisible(false)
    },
    onConfirm = {
      updateVisible(false)
      updatePreset(snapshotPreset)
    },
    modifier = modifier.width(sizeModalFit),
//    label = stringResource(Res.string.prompt_gamma_arfcn_cfg),
    scroll = false, // Disable scrolling to avoid conflict with LazyColumn
  ) {
    Radio(
      value = presets.indexOf(snapshotPreset),
      values = presets,
      onValueChange = { snapshotPreset = presets[it] },
      layout = RadioLayout.Vertical,
      modifier = Modifier.padding(horizontal = MehTheme.spacing.spacing05),
    )
  }
}

@Composable
fun CellConfigRow(
  cellConfig: CellConfig,
  removeEnabled: Boolean = true,
  onRemove: () -> Unit,
  onArfcnChange: (Int) -> Unit,
  onPciChange: (Int) -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth(),
  ) {
    // ARFCN
    Input(
      value = if (cellConfig.arfcn > 0) cellConfig.arfcn.toString() else "",
      onValueChange = { value ->
        value.toIntOrNull()?.let { onArfcnChange(it) }
      },
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.size(Spacing.spacing04))
    // PCI
    Input(
      value = cellConfig.pci.toString(),
      onValueChange = { value ->
        value.toIntOrNull()?.let { onPciChange(it) }
      },
      modifier = Modifier.width(80.dp),
    )

    // Remove Button
    MonoIconButton(
      onClick = onRemove,
      icon = "trash-can",
      iconSize = IconSize.Small,
      enabled = removeEnabled,
    )
  }
}
