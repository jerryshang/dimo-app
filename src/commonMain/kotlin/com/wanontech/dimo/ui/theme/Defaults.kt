package com.wanontech.dimo.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.tireless.meh.theme.ControlSize

// carbon palette
// colors for texts and icons, on grey100
object Grey {
  val colorWhite = Color(0xFFFFFFFF)
  val colorGrey10 = Color(0xFFF4F4F4)
  val colorGrey20 = Color(0xFFE0E0E0)
  val colorGrey30 = Color(0xFFC6C6C6)
  val colorGrey40 = Color(0xFFA8A8A8)
  val colorGrey50 = Color(0xFF8D8D8D)

  // colors for texts and icons, on grey10
  val colorGrey60 = Color(0xFF6F6F6F)
  val colorGrey70 = Color(0xFF525252)
  val colorGrey80 = Color(0xFF393939)
  val colorGrey90 = Color(0xFF262626)
  val colorBlack = Color(0xFF000000)

  // for top bar only, light/dark mode
  val colorGrey100 = Color(0xFF161616)
}

object Colors {
  private val layerOdd = Grey.colorWhite
  private val layerEven = Grey.colorGrey20

  val success = Color(0xFF42BE65)
  val error = Color(0xFFDA1E28)
  val warning = Color(0xFFF1C21B)
  val information = Color(0xFF0043CE)
  val highlight = Color.Blue
  val accent = Color(0xFFFF5733)

  val background: Color = layerOdd
  val divider: Color = Grey.colorGrey50
  val widget: Color = Grey.colorGrey100.copy(alpha = 0.7f)
  val container: Color = layerEven
  val locked: Color = Grey.colorGrey30
  val block: Color = layerOdd
  val dialog: Color = layerEven.copy(alpha = 0.9f)
  val tag: Color = layerEven

  object Dark {
    val background: Color = Grey.colorGrey100.copy(alpha = 0.95f)

    // on grey 100/90
    val emphasized = Grey.colorWhite
    val active = Grey.colorGrey10
    val idle = Grey.colorGrey30
    val disabled = Grey.colorGrey70
  }

  // on grey 0/10
  val emphasized = Grey.colorBlack
  val active = Grey.colorGrey90
  val idle = Grey.colorGrey50
  val disabled = Grey.colorGrey20
}

object Types {
  // top bar text
  val title = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Normal, fontFamily = FontFamily.Monospace)

  // dialog title
  val dialog = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
  val body = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal)
  val bold = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
  val hud = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
}

// screen dp
// dji pm430 (pro enterprise): 768 * 432
// dji rm700 768 * 480

object Sizes {
  val interactive = 32.dp
  val icon = 24.dp
  val sub = 14.dp
  val buttonBigger = 48.dp
  val iconBigger = 36.dp

//  val topBarHeight = 40.dp
  val topBarHeight = ControlSize.Medium.dp
  val bottomBarHeight = 60.dp
  val dialogBarHeight = 48.dp

  val cornerRadius = Spacings.spacing02
  val rowGutter = Spacings.spacing02
  val colGutter = Spacings.spacing02
  val barGutter = Spacings.spacing03

  val containerPadding = Spacings.spacing04
  val blockPadding = Spacings.spacing03
  val barPadding = Spacings.spacing02

  // for icon, keep same size with SlimIconButton
  val iconPadding = Spacings.spacing02

  val dialogMaxWidth = 600.dp
  val dialogMaxHeight = 320.dp

  val label = 160.dp

  val subjectIndicatorMaxHeight = 200.dp
  val subjectIndicatorWidth = 280.dp
}

object Spacings {
  private val spacingBase = 2.dp
  val spacing01 = spacingBase * 1
  val spacing02 = spacingBase * 2
  val spacing03 = spacingBase * 4
  val spacing04 = spacingBase * 6
  val spacing05 = spacingBase * 8
  val spacing06 = spacingBase * 12
  val spacing07 = spacingBase * 16
}
