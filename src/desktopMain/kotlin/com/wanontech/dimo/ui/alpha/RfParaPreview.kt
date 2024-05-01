import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.module.alpha.duplexMode
import com.wanontech.dimo.ui.alpha.FuncPara
import com.wanontech.dimo.ui.alpha.RfPara

@Composable
@Preview
fun PreviewRfPara() {
  RfPara(
    duplexMode = DuplexMode.TDD,
    rfPara =
      MessageRecvRfPara(
        eutraBand = Band.B1,
        dlEarfcn = 100,
        frameStructureType = MessageRecvRfPara.FrameStructureType.TDD,
        ulEarfcn = 18100,
      ),
    bandsPara = MessageRecvPollBand(interBandPollCfgs = listOf()),
    enqueue = {},
  )
}

@Composable
@Preview
fun PreviewFuncPara() {
  FuncPara(para = MessageRecvFunctionPara(mnc = "00"), enqueue = {})
}
