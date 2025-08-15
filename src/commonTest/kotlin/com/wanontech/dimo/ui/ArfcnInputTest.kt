package com.wanontech.dimo.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.cd_arfcn_band_dropdown_collapsed
import com.wanontech.dimo.resources.cd_arfcn_band_dropdown_expanded
import org.jetbrains.compose.resources.stringResource
import kotlin.test.Test

class ArfcnInputTest {
  //  @Test
  @OptIn(ExperimentalTestApi::class)
  fun `inputs should be displayed`() =
    runComposeUiTest {
      var cdDropdownExpanded = ""
      var cdDropdownCollapsed = ""
      setContent {
        cdDropdownExpanded = stringResource(Res.string.cd_arfcn_band_dropdown_expanded)
        cdDropdownCollapsed = stringResource(Res.string.cd_arfcn_band_dropdown_collapsed)
        ArfcnInput(arfcn = Arfcn.Unspecified)
      }

      onNodeWithContentDescription(cdDropdownCollapsed).assertIsDisplayed()
      onNodeWithContentDescription(cdDropdownCollapsed).performClick()
      onNodeWithContentDescription(cdDropdownExpanded).assertIsDisplayed()
    }
}
