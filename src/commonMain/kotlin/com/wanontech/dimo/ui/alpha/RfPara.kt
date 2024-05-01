package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.AlphaMessageProcessor.Companion.initMessages
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.ui.FormDialog
import com.wanontech.helper.log
import compose.icons.TablerIcons
import compose.icons.tablericons.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RfPara(
  duplexMode: DuplexMode,
  rfPara: MessageRecvRfPara,
  bandsPara: MessageRecvPollBand,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton({
    showDialog.targetState = true
  }) {
    Icon(
      imageVector = TablerIcons.Settings,
      "rf settings",
      modifier = Modifier.size(24.dp),
    )
  }

  val bands = remember { mutableStateListOf<BandConfig>() }
  LaunchedEffect(true) {
    log("RfPara", "$rfPara")
    if (bandsPara.boolPoll) {
      bandsPara.interBandPollCfgs.filter { it.dlEarfcns.isNotEmpty() }
        .map { BandConfig(it.band, it.dlEarfcns[0], it.gpsOffset) }
        .forEach { bands.add(it) }
    } else {
      // FIXME: gps offset should be from else where
      bands.add(BandConfig(rfPara.eutraBand, rfPara.dlEarfcn, 0))
    }
    (0 until (5 - bands.size)).forEach { _ ->
      bands.add(BandConfig(Band.Unknown, 0, 0))
    }
  }

  AnimatedVisibility(showDialog) {
    var para by remember { mutableStateOf(rfPara) }
    FormDialog(
      "RF Config",
      rfPara,
      toggle = { showDialog.targetState = it },
      action = {
        println("BANDS!!!")
        bands.forEach { println(it) }
        val main = bands[0]
        enqueue(
          MessageAlpha(
            RecvPktType.RecvRfPara,
            para.copy(
              eutraBand = main.band,
              dlEarfcn = main.earfcn,
              ulEarfcn = main.ulEarfcn,
              // fixme!!!!
              frameStructureType = MessageRecvRfPara.FrameStructureType.FDD,
            ),
          ),
        )

        enqueue(
          MessageAlpha(
            RecvPktType.RecvPollBand,
            MessageRecvPollBand(
              boolPoll = true,
              interBandPollCfgs =
                bands.filter { it.band != Band.Unknown }.map {
                  MessageRecvPollBand.InterBandPollCfg(
                    band = it.band,
                    dlEarfcns = listOf(it.earfcn),
                    gpsOffset = 0,
                  )
                },
            ),
          ),
        )

        // FIXME remove to the proper place
        CoroutineScope(Dispatchers.IO).launch {
          delay(100)
          initMessages.forEach { enqueue(it) }
        }

        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      modifier = modifier,
    ) { _, _ ->
      // band
      Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        bands.forEachIndexed { index, bandConfig ->
          BandConfigInput(bandConfig, { bands[index] = it }, main = index == 0)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Attenuation TX1",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = para.tx1PowerAttenuation.toString(),
          onValueChange = {
            para = para.copy(tx1PowerAttenuation = it.toInt())
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = "-20~70")
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Attenuation TX2",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = para.tx2PowerAttenuation.toString(),
          onValueChange = {
            if (it.isNotBlank()) {
              para = para.copy(tx2PowerAttenuation = it.toInt())
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        Text(text = "-20~70")
      }
    }
  }
}
