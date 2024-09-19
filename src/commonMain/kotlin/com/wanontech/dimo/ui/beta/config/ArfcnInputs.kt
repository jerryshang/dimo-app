package com.wanontech.dimo.ui.beta.config

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_dlearfcn
import com.wanontech.dimo.resources.label_ulearfcn
import com.wanontech.dimo.ui.shared.InputField
import com.wanontech.dimo.ui.shared.InputFields
import compose.icons.TablerIcons
import compose.icons.tablericons.Trash
import org.jetbrains.compose.resources.stringResource

@Suppress("UNCHECKED_CAST")
inline fun <reified T> Map<String, InputField<out Any>>.getTyped(key: String): InputField<T> = this[key] as InputField<T>

@Composable
fun ArfcnInputs(
  duplexMode: DuplexMode,
  fields: InputFields,
  enabled: Boolean,
  updateField: (String, String) -> Unit,
) {
  val fieldBand: InputField<Band> = fields.holder.getTyped("band")
  val fieldDlearfcn: InputField<Int> = fields.holder.getTyped("dlearfcn")
  val fieldUlearfcn: InputField<Int> = fields.holder.getTyped("ulearfcn")
//  val fieldPlmn: InputField<String> = fields.holder.getTyped("plmn")

  Row(verticalAlignment = Alignment.CenterVertically) {
    BandSelect(
      duplexMode = duplexMode,
      selected = fieldBand.fromString(fieldBand.value)!!,
      enabled = enabled,
      modifier = Modifier.requiredWidth(120.dp),
    ) {
      updateField("band", it.toString())
    }

    OutlinedTextField(
      value = fieldDlearfcn.value,
      onValueChange = {
        updateField("dlearfcn", it)
        updateField(
          "ulearfcn",
          (
            if (DuplexMode.FDD == duplexMode) {
              ("0" + it.filter(Char::isDigit)).toInt() + 18_000
            } else {
              255
            }
          ).toString(),
        )
      },
      modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
      enabled = enabled,
      label = {
        Text(
          text = stringResource(Res.string.label_dlearfcn),
          style = MaterialTheme.typography.labelSmall,
        )
      },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
    )

    OutlinedTextField(
      value = fieldUlearfcn.value,
      onValueChange = {},
      modifier = Modifier.requiredWidth(120.dp).padding(horizontal = 4.dp),
      label = {
        Text(
          text = stringResource(Res.string.label_ulearfcn),
          style = MaterialTheme.typography.labelSmall,
        )
      },
      enabled = enabled,
      readOnly = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
    )

//    OutlinedTextField(
//      value = fieldPlmn.value,
//      onValueChange = {
//        updateField("plmn", it)
//      },
//      modifier = Modifier.requiredWidth(100.dp).padding(horizontal = 4.dp),
//      enabled = enabled,
//      label = {
//        Text(
//          text = stringResource(Res.string.label_plmn),
//          style = MaterialTheme.typography.labelSmall,
//        )
//      },
//      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//      singleLine = true,
//    )

    IconButton(
      {
        updateField("band", Band.Unspecified.name)
        updateField("dlearfcn", "0")
        updateField("ulearfcn", "0")
//        updateField("plmn", "")
      },
      modifier = Modifier,
      enabled = enabled,
    ) {
      Icon(
        imageVector = TablerIcons.Trash,
        "reset",
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
