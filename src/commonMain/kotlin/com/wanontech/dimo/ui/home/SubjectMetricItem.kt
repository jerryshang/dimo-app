package com.wanontech.dimo.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.helper.gtZeroOrEmpty
import com.wanontech.dimo.helper.positiveOrEmpty
import com.wanontech.dimo.jsonSerde
import com.wanontech.dimo.ui.LocalFocusOnEin
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import com.wanontech.dimo.ui.toAlpha
import com.wanontech.helper.dummyEin
import io.github.aakira.napier.Napier
import kotlinx.datetime.Clock
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

@Composable
fun SubjectMetricItem(
  subjectSummary: SubjectSummary,
  modifier: Modifier = Modifier,
) {
  val subject = subjectSummary.subject
  val summary = subjectSummary.summaries.values.first()
  val prefs = LocalPrefs.current
  val expired = summary.lastT < Clock.System.now() - 1.seconds
  val ssi =
    if (expired) {
      0.0f
    } else {
      min(
        summary.lastSsi * prefs.module.ssiScale.max,
        prefs.module.ssiScale.max
          .toFloat(),
      )
    }

  val ext =
    summary.lastBoardExt?.let {
      try {
        jsonSerde.decodeFromString<ModuleExt>(it)
      } catch (e: Exception) {
        Napier.e("SubjectMetricItem: $e")
        null
      }
    } ?: ModuleExt.None

  val focusedEin = LocalFocusedEin.current
  val focusOnEin = LocalFocusOnEin.current

  val focused = focusedEin == subject.ein

  Row(
    modifier =
      modifier
        .clickable {
          if (focusedEin != subject.ein) {
            focusOnEin(subject.ein)
          } else {
            focusOnEin(dummyEin)
          }
        }.padding(Sizes.blockPadding)
        .border(
          2.dp,
          if (focused) Colors.accent else Color.Unspecified,
          MaterialTheme.shapes.extraSmall,
        ),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.weight(1.0f), contentAlignment = Alignment.CenterStart) {
      LinearProgressIndicator(
        progress = { ssi / prefs.module.ssiScale.max },
        trackColor = Colors.Dark.disabled,
        color = Colors.accent.copy(alpha = summary.lastSsi.toAlpha()),
        modifier = Modifier.fillMaxWidth().requiredHeight(32.dp),
      )
      Row(
        modifier = Modifier.padding(horizontal = Sizes.blockPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Text(
          text =
            if (subject.note.isNullOrBlank()) {
              "${subject.ein.take(4)}...${
                subject.ein.takeLast(
                  4,
                )
              }"
            } else {
              subject.note
            },
          style = Types.bold,
          fontFamily = FontFamily.SansSerif,
          fontWeight = if (focused) FontWeight.Bold else FontWeight.Normal,
          color = Colors.Dark.active,
        )
        Spacer(Modifier.weight(1f))
        Text(
          text = if (ssi.isNaN()) "" else ssi.roundToInt().positiveOrEmpty(),
          style = Types.body,
          fontFamily = FontFamily.SansSerif,
          fontWeight = if (focused) FontWeight.Bold else FontWeight.Normal,
          color = Colors.Dark.active,
        )
      }
    }
    if (prefs.engineering.engineeringEnabled && false) {
      Column(
        modifier = Modifier.requiredWidth(48.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = ssi.gtZeroOrEmpty(),
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.SansSerif,
          color = if (expired) Colors.Dark.disabled else Colors.Dark.idle,
        )
        Text(
          text = ext.ssi.gtZeroOrEmpty(),
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.SansSerif,
          color = if (expired) Colors.Dark.disabled else Colors.Dark.idle,
        )
      }
    }
  }
}
