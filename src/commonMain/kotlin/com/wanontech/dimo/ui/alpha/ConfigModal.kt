package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.alpha.queryAlphaParas
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.ALPHA_BANDS
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.module.alpha.ChinaOperator
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvAlignGps
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPlmnPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand.Companion.TOTAL_INTER_BANDS
import com.wanontech.dimo.module.alpha.duplexMode
import com.wanontech.dimo.module.alpha.powerLevels
import com.wanontech.dimo.module.alpha.toFrameStructureType
import com.wanontech.dimo.module.alpha.toPowerLevel
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_group_arfcns
import com.wanontech.dimo.resources.label_operator
import com.wanontech.dimo.resources.label_power
import com.wanontech.dimo.resources.label_power_high
import com.wanontech.dimo.resources.label_power_low
import com.wanontech.dimo.resources.prompt_board_config
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.ArfcnInput
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.toArfcn
import com.wanontech.dimo.ui.toBandConfig
import dev.tireless.meh.FormLabel
import dev.tireless.meh.FormModal
import dev.tireless.meh.Radio
import dev.tireless.meh.Slider
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.sizeModalWide
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConfigModal(
  board: Board.BoardAlpha,
  modifier: Modifier = Modifier,
) {
  val eventHolder = LocalEventsHolder.current
  val enqueue = LocalEnqueue.current
  val updateUi = LocalUpdateUiState.current

  val postEvent: (String) -> Unit = { eventHolder.log(message = it) }

  var currentOperator by remember(board.funcPara) {
    mutableStateOf(ChinaOperator.ofMnc(board.funcPara?.mnc))
  }

  val currentBands =
    remember(board.rfPara, board.bandsPara, currentOperator) {
      mutableStateListOf<BandConfig>().apply {
        if (board.bandsPara?.boolPoll == true) {
          board.bandsPara!!
            .interBandPollCfgs
            .filter { it.dlEarfcns.isNotEmpty() }
            .map { cfg ->
              BandConfig(
                cfg.band,
                cfg.dlEarfcns[0],
                currentOperator.gpsOffset?.let { cfg.gpsOffset },
              )
            }.forEach { add(it) }
        } else {
          board.rfPara?.let {
            add(BandConfig(it.eutraBand, it.dlEarfcn, currentOperator.gpsOffset))
          }
        }
        (0 until (TOTAL_INTER_BANDS - size)).forEach { _ ->
          add(BandConfig(Band.Unspecified, 0, currentOperator.gpsOffset))
        }
      }
    }
  var currentPowerLevel by remember(board.rfPara) {
    mutableStateOf(
      board.rfPara?.tx1PowerAttenuation?.toPowerLevel() ?: 10,
    )
  }
  val currentRfPara by remember(board.rfPara) { mutableStateOf(board.rfPara) }
  val currentFunPara by remember(board.funcPara) { mutableStateOf(board.funcPara) }

  FormModal(
    visible = true,
    title = stringResource(Res.string.title_config),
    label = stringResource(Res.string.prompt_board_config),
    onDismiss = { updateUi(Modal.None) },
    onConfirm = {
      val main = currentBands[0]

      CoroutineScope(Job()).launch {
        // 0x11 func
        enqueue(
          MessageAlpha(
            RecvPktType.RecvFunctionPara,
            MessageRecvFunctionPara(
              mnc = currentOperator.mnc,
              controlRange =
                currentFunPara?.controlRange
                  ?: MessageRecvFunctionPara.ControlRange.All,
              controlMode =
                currentFunPara?.controlMode
                  ?: MessageRecvFunctionPara.ControlMode.Repeatedly,
            ),
          ),
        )
        postEvent("0x11 sent.")

        // 0x15 plmn
        enqueue(
          MessageAlpha(
            RecvPktType.RecvPlmnPara,
            MessageRecvPlmnPara(
              plmns =
                currentOperator.mncs.map {
                  MessageRecvPlmnPara.Plmn(
                    currentOperator.mcc,
                    it,
                  )
                },
            ),
          ),
        )
        postEvent("0x15 sent.")

        // 0xb2 poll band
        enqueue(
          MessageAlpha(
            RecvPktType.RecvPollBand,
            MessageRecvPollBand(
              boolPoll = currentBands.count { it.band != Band.Unknown && it.band != Band.Unspecified } > 1,
              interBandPollCfgs =
                currentBands.filter { it.band != Band.Unknown && it.band != Band.Unspecified }.map {
                  Napier.i("band: ${it.band}, ${it.earfcn}")
                  MessageRecvPollBand.InterBandPollCfg(
                    band = it.band,
                    dlEarfcns = listOf(it.earfcn ?: 0),
                    gpsOffset = it.gpsOffset ?: it.band.defaultGpsOffset,
                  )
                },
            ),
          ),
        )
        postEvent("0xb2 sent.")

        // 0xe0 gps
        enqueue(
          MessageAlpha(
            RecvPktType.RecvAlignGps,
            MessageRecvAlignGps(offset = main.gpsOffset ?: main.band.defaultGpsOffset),
          ),
        )

        currentRfPara?.let {
          // 0x07 rf
          enqueue(
            MessageAlpha(
              RecvPktType.RecvRfPara,
              it.copy(
                eutraBand = main.band,
                dlEarfcn = main.earfcn ?: 0,
                ulEarfcn = main.ulEarfcn ?: 0,
                frameStructureType = currentOperator.duplexMode.toFrameStructureType(),
                tx1PowerAttenuation = powerLevels[currentPowerLevel] ?: 0,
                tx2PowerAttenuation = powerLevels[currentPowerLevel] ?: 0,
              ),
            ),
          )
          postEvent("0x07 sent.")
        }

        delay(1000)

        queryAlphaParas(100, enqueue)
      }
      updateUi(Modal.None)
    },
    modifier = modifier.width(sizeModalWide),
  ) {
    // power level
    Slider(
      value = currentPowerLevel.toFloat(),
      onValueChange = { currentPowerLevel = it.toInt() },
      valueRange = 0f..10f,
      steps = 10,
      startLabel = stringResource(Res.string.label_power_low),
      endLabel = stringResource(Res.string.label_power_high),
      label = stringResource(Res.string.label_power),
    )

    // operator
    val options =
      ChinaOperator.entries
        .filterNot { it == ChinaOperator.Unknown }
        .filter { it.duplexMode == board.duplexMode() }
    Radio(
      value = options.indexOf(currentOperator),
      onValueChange = { currentOperator = options[it] },
      values = options.map { it.note },
      label = stringResource(Res.string.label_operator),
    )

    // bands
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp)) {
      FormLabel(text = stringResource(Res.string.label_group_arfcns))
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing02.dp),
      ) {
        currentBands.forEachIndexed { idx, bandConfig ->
          ArfcnInput(
            arfcn = bandConfig.toArfcn(),
            updateArfcn = { currentBands[idx] = it.toBandConfig() },
            bands = ALPHA_BANDS.toList(),
            modifier = Modifier,
            showLabel = idx == 0,
          )
        }
      }
    }
  }
}
