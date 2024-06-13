import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.beta.BandPowerDecrease
import com.wanontech.dimo.module.beta.MessageBeta
import com.wanontech.dimo.module.beta.lmt.MessageMultiBandPowerDecreaseCfg
import com.wanontech.dimo.module.beta.lmt.MessageMultiBandPowerDecreaseQuery
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.title_power
import com.wanontech.dimo.ui.FormDialog
import compose.icons.TablerIcons
import compose.icons.tablericons.Bolt
import org.jetbrains.compose.resources.stringResource

@Composable
fun BandPowerInvoker(
  module: Module.ModuleBeta,
  enqueue: (MessageBeta) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }

  IconButton({
    enqueue(MessageMultiBandPowerDecreaseQuery())
    showDialog.targetState = true
  }, enabled = module.configurable) {
    Icon(
      imageVector = TablerIcons.Bolt,
      "power",
      modifier = Modifier.size(24.dp),
      tint = if (module.active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
    )
  }

  val defaultDecreases =
    remember {
      Band.entries.filter { it.mode == DuplexMode.TDD || it.mode == DuplexMode.FDD }
        .map { BandPowerDecrease(it, 0) }
    }

  var current by remember(module.powerDecreases) {
    mutableStateOf(
      defaultDecreases.map { d ->
        d.copy(
          powerDecrease =
            module.powerDecreases.firstOrNull { it.band == d.band }?.powerDecrease
              ?: 0,
        )
      },
    )
  }

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_power),
      initial = current,
      action = {
        showDialog.targetState = false
        enqueue(MessageMultiBandPowerDecreaseCfg(current))
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) {
      // tdd bands
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        current.filter { it.band.mode == DuplexMode.TDD }.map {
          Text(
            text = it.band.note,
            modifier = Modifier.fillMaxWidth().weight(1f),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // power decrease
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        current.filter { it.band.mode == DuplexMode.TDD }.map { bp ->
          TextField(
            value = bp.powerDecrease.toString(),
            onValueChange = {
              if (it.isNotEmpty()) {
                current =
                  current.map { item ->
                    if ((item.band) == bp.band) {
                      item.copy(powerDecrease = it.toInt())
                    } else {
                      item
                    }
                  }
              }
            },
            modifier = Modifier.fillMaxWidth().weight(1f),
          )
        }
      }

      // fdd bands
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        current.filter { it.band.mode == DuplexMode.FDD }.map {
          Text(
            text = it.band.note,
            modifier = Modifier.fillMaxWidth().weight(1f),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // power decrease
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        current.filter { it.band.mode == DuplexMode.FDD }.map { bp ->
          TextField(
            value = bp.powerDecrease.toString(),
            onValueChange = {
              if (it.isNotEmpty()) {
                current =
                  current.map { item ->
                    if ((item.band) == bp.band) {
                      item.copy(powerDecrease = it.toInt())
                    } else {
                      item
                    }
                  }
              }
            },
            modifier = Modifier.fillMaxWidth().weight(1f),
          )
        }
      }
    }
  }
}
