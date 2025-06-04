package com.wanontech.dimo.ui.gamma

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.gamma.GammaPrefs
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_gamma_arfcn_poll_interval
import com.wanontech.dimo.resources.label_gamma_board_timeout
import com.wanontech.dimo.resources.label_gamma_cell_config_timeout
import com.wanontech.dimo.resources.label_gamma_cmd_nb_cfg_timeout
import com.wanontech.dimo.resources.label_gamma_cmd_pa_cfg_timeout
import com.wanontech.dimo.resources.label_gamma_pci_poll
import com.wanontech.dimo.resources.label_gamma_relay_mode
import com.wanontech.dimo.resources.label_gamma_reset_advanced_config
import com.wanontech.dimo.resources.label_gamma_reset_cells_when_reconnect
import com.wanontech.dimo.resources.label_gamma_scan_rounds
import com.wanontech.dimo.resources.label_gamma_tac_poll_interval
import com.wanontech.dimo.resources.prompt_gamma_advanced_config
import com.wanontech.dimo.resources.prompt_gamma_arfcn_poll_interval
import com.wanontech.dimo.resources.prompt_gamma_board_timeout
import com.wanontech.dimo.resources.prompt_gamma_cell_config_timeout
import com.wanontech.dimo.resources.prompt_gamma_cmd_nb_cfg_timeout
import com.wanontech.dimo.resources.prompt_gamma_cmd_pa_cfg_timeout
import com.wanontech.dimo.resources.prompt_gamma_scan_rounds
import com.wanontech.dimo.resources.prompt_gamma_tac_poll_interval
import com.wanontech.dimo.resources.title_gamma_advanced_config
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.Button
import dev.tireless.meh.ButtonType
import dev.tireless.meh.CheckOption
import dev.tireless.meh.FormModal
import dev.tireless.meh.Input
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.sizeModalWide
import org.jetbrains.compose.resources.stringResource

@Composable
fun AdvancedConfigModal(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val updateUi = LocalUpdateUiState.current

  var snapshotPrefs by remember(prefs.gammaPrefs) { mutableStateOf(prefs.gammaPrefs) }

  FormModal(
    visible = true,
    title = stringResource(Res.string.title_gamma_advanced_config),
    onDismiss = {
      updateUi(Modal.None)
    },
    onConfirm = {
      updateUi(Modal.None)
      updatePrefs(prefs.copy(gammaPrefs = snapshotPrefs))
    },
    modifier = modifier.width(sizeModalWide),
    label = stringResource(Res.string.prompt_gamma_advanced_config),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Input(
        value = snapshotPrefs.cellDuration.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              cellDuration =
                it.toLongOrNull()?.let { value -> if (value > 0L) value else 60 }
                  ?: 60,
            )
        },
        label = stringResource(Res.string.label_gamma_arfcn_poll_interval),
        helper = stringResource(Res.string.prompt_gamma_arfcn_poll_interval),
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(MehTheme.spacing.spacing03))
      Input(
        value = snapshotPrefs.tacPollingInterval.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              tacPollingInterval =
                it.toLongOrNull()?.let { value -> if (value > 0L) value else 0 }
                  ?: 0,
            )
        },
        label = stringResource(Res.string.label_gamma_tac_poll_interval),
        helper = stringResource(Res.string.prompt_gamma_tac_poll_interval),
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Input(
        value = snapshotPrefs.cellConfigTimeout.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              cellConfigTimeout =
                it.toLongOrNull()?.let { value -> if (value > 0L) value else 60 }
                  ?: 60,
            )
        },
        label = stringResource(Res.string.label_gamma_cell_config_timeout),
        helper = stringResource(Res.string.prompt_gamma_cell_config_timeout),
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(MehTheme.spacing.spacing03))
      Input(
        value = snapshotPrefs.cmdCfgNbTimeout.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              cmdCfgNbTimeout =
                it.toLongOrNull()?.let { value -> if (value > 0L) value else 0 }
                  ?: 0,
            )
        },
        label = stringResource(Res.string.label_gamma_cmd_nb_cfg_timeout),
        helper = stringResource(Res.string.prompt_gamma_cmd_nb_cfg_timeout),
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(MehTheme.spacing.spacing03))
      Input(
        value = snapshotPrefs.cmdCfgPaTimeout.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              cmdCfgPaTimeout =
                it.toLongOrNull()?.let { value -> if (value > 0L) value else 0 }
                  ?: 0,
            )
        },
        label = stringResource(Res.string.label_gamma_cmd_pa_cfg_timeout),
        helper = stringResource(Res.string.prompt_gamma_cmd_pa_cfg_timeout),
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Input(
        value = snapshotPrefs.boardTimeout.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              boardTimeout =
                it.toLongOrNull()?.let { value -> if (value > 0L) value else 13 }
                  ?: 13,
            )
        },
        label = stringResource(Res.string.label_gamma_board_timeout),
        helper = stringResource(Res.string.prompt_gamma_board_timeout),
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Input(
        value = snapshotPrefs.scanRounds.toString(),
        onValueChange = {
          snapshotPrefs =
            snapshotPrefs.copy(
              scanRounds =
                it.toIntOrNull()?.let { value -> if (value > 0) value else 1 }
                  ?: 1,
            )
        },
        label = stringResource(Res.string.label_gamma_scan_rounds),
        helper = stringResource(Res.string.prompt_gamma_scan_rounds),
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      CheckOption(
        isSelected = snapshotPrefs.resetWhenConnect,
        onClick = {
          snapshotPrefs = snapshotPrefs.copy(resetWhenConnect = !snapshotPrefs.resetWhenConnect)
        },
        color = MehTheme.colors.iconSecondary,
        label = stringResource(Res.string.label_gamma_reset_cells_when_reconnect),
      )
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      CheckOption(
        isSelected = snapshotPrefs.pciPolling,
        onClick = {
          snapshotPrefs = snapshotPrefs.copy(pciPolling = !snapshotPrefs.pciPolling)
        },
        color = MehTheme.colors.iconSecondary,
        label = stringResource(Res.string.label_gamma_pci_poll),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      CheckOption(
        isSelected = snapshotPrefs.relayEnabled,
        onClick = {
          snapshotPrefs = snapshotPrefs.copy(relayEnabled = !snapshotPrefs.relayEnabled)
        },
        color = MehTheme.colors.iconSecondary,
        label = stringResource(Res.string.label_gamma_relay_mode),
      )
      Spacer(modifier = Modifier.width(MehTheme.spacing.spacing03))
      Input(
        value = snapshotPrefs.relayHost,
        onValueChange = {
          snapshotPrefs = snapshotPrefs.copy(relayHost = it)
        },
        enabled = snapshotPrefs.relayEnabled,
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Button(
        text = stringResource(Res.string.label_gamma_reset_advanced_config),
        onClick = { snapshotPrefs = GammaPrefs() },
        buttonType = ButtonType.Ghost,
      )
    }
  }
}
