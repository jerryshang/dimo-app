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
import com.wanontech.dimo.ui.toAlpha
import com.wanontech.helper.dummyEin
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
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
        summary.lastSsi * prefs.board.ssiScale.max,
        prefs.board.ssiScale.max
          .toFloat(),
      )
    }

  val ext =
    summary.lastBoardExt?.let {
      try {
        jsonSerde.decodeFromString<ModuleExt>(it)
      } catch (e: Exception) {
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
        }.padding(Spacing.spacing03)
        .border(
          2.dp,
          if (focused) MehTheme.colors.supportAccent else Color.Unspecified,
          MaterialTheme.shapes.medium,
        ),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.weight(1.0f), contentAlignment = Alignment.CenterStart) {
      LinearProgressIndicator(
        progress = { ssi / prefs.board.ssiScale.max },
        trackColor = MehTheme.colors.iconDisabled,
        color = MehTheme.colors.supportAccent.copy(alpha = summary.lastSsi.toAlpha() * 100f),
        modifier = Modifier.fillMaxWidth().requiredHeight(32.dp),
      )
      Row(
        modifier = Modifier.padding(horizontal = Spacing.spacing03),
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
          style = MehTheme.typography.body01,
          fontFamily = FontFamily.SansSerif,
          fontWeight = if (focused) FontWeight.Bold else FontWeight.Normal,
          color = MehTheme.colors.textPrimary,
        )
        Spacer(Modifier.weight(1f))
        Text(
          text = if (ssi.isNaN()) "" else ssi.roundToInt().positiveOrEmpty(),
          style = MehTheme.typography.body01,
          fontFamily = FontFamily.SansSerif,
          fontWeight = if (focused) FontWeight.Bold else FontWeight.Normal,
          color = MehTheme.colors.textPrimary,
        )
      }
    }
    if (prefs.engineering.engineeringEnabled) {
      Column(
        modifier = Modifier.requiredWidth(48.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = ssi.gtZeroOrEmpty(),
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.SansSerif,
          color = if (expired) MehTheme.colors.textDisabled else MehTheme.colors.textSecondary,
        )
        Text(
          text = ext.ssi.gtZeroOrEmpty(),
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.SansSerif,
          color = if (expired) MehTheme.colors.textDisabled else MehTheme.colors.textSecondary,
        )
      }
    }
  }
}
