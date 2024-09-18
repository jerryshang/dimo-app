import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.ui.alpha.ConfigDialog
import com.wanontech.dimo.ui.alpha.FuncPara

@Composable
@Preview
fun PreviewRfPara() {
  ConfigDialog(
//    duplexMode = DuplexMode.TDD,
    board =
      Board.BoardAlpha.None.apply {
        rfPara =
          MessageRecvRfPara(
            eutraBand = Band.B1,
            dlEarfcn = 100,
            frameStructureType = MessageRecvRfPara.FrameStructureType.TDD,
            ulEarfcn = 18100,
          )
        bandsPara = MessageRecvPollBand(interBandPollCfgs = listOf())
      },
    enqueue = {},
  )
}

@Composable
@Preview
fun PreviewFuncPara() {
  FuncPara(para = MessageRecvFunctionPara(mnc = "00"), enqueue = {})
}
