package com.wanontech.dimo.ui.gamma

import androidx.compose.foundation.layout.Row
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

@Composable
fun PrefsModal(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val updateUi = LocalUpdateUiState.current

  var snapshotPrefs by remember(prefs.gammaPrefs) { mutableStateOf(prefs.gammaPrefs) }

  FormModal(
    visible = true,
    title = "高级配置",
    onDismiss = {
      updateUi(Modal.None)
    },
    onConfirm = {
      updateUi(Modal.None)
      updatePrefs(prefs.copy(gammaPrefs = snapshotPrefs))
    },
    modifier = modifier.width(sizeModalWide),
    label = "请谨慎调整",
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Button(
        text = "加载默认配置",
        onClick = { snapshotPrefs = GammaPrefs() },
        buttonType = ButtonType.Secondary,
      )
    }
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
        label = "频点轮询间隔（秒）",
        helper = "默认值为 60",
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
        label = "主板重连时重置状态",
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
        label = "启用 PCI 轮询",
      )
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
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
        label = "TAC 轮询间隔（秒）",
        helper = "默认值为 10，设置为 0 则不轮询",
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
        label = "中继模式",
      )
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Input(
        value = snapshotPrefs.relayHost,
        onValueChange = {
          snapshotPrefs = snapshotPrefs.copy(relayHost = it)
        },
        enabled = snapshotPrefs.relayEnabled,
      )
    }
  }
}
