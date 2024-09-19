package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.home.widget.CapturesIndicator
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types

@Composable
fun MeasurePanel(
  subjectSummaries: List<SubjectSummary>,
  captureSummaries: List<EinSummary>,
  modifier: Modifier = Modifier,
) {
  val module = LocalBoard.current

  val detecting by remember(subjectSummaries, module) {
    mutableStateOf(
//      module.functionMode == FunctionMode.Detect ||
      subjectSummaries.isNotEmpty(),
    )
  }

  Row(
    modifier =
      modifier
        .background(
          color = Colors.widget,
          shape = RoundedCornerShape(Sizes.cornerRadius),
        ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
  ) {
    if (!detecting) {
      CapturesIndicator(
        captures = captureSummaries,
        modifier = Modifier.requiredWidth(160.dp),
        style = Types.hud,
      )
    } else {
      CapturesIndicator(
        captures = captureSummaries,
        modifier = Modifier.requiredWidth(100.dp),
        style = Types.body,
      )
      VerticalDivider(modifier = Modifier.height(36.dp), thickness = 1.dp, color = Colors.divider)
    }

    if (detecting) {
      LazyColumn(
        modifier =
          Modifier
            .requiredWidth(240.dp)
            .heightIn(min = 0.dp, max = 96.dp),
        verticalArrangement = Arrangement.spacedBy(Sizes.rowGutter),
      ) {
        items(subjectSummaries) {
          SubjectMetricItem(
            subjectSummary = it,
            modifier =
              Modifier
                .padding(Sizes.blockPadding)
                .fillMaxWidth()
                .background(
                  color = Color.Unspecified,
                  shape = MaterialTheme.shapes.extraSmall,
                ),
          )
        }
      }
    }
  }
}
