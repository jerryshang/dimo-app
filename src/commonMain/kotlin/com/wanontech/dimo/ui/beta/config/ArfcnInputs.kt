package com.wanontech.dimo.ui.beta.config

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.DuplexMode
import com.wanontech.dimo.ui.Arfcn
import com.wanontech.dimo.ui.ArfcnInput
import com.wanontech.dimo.ui.shared.InputField
import com.wanontech.dimo.ui.shared.InputFields

@Suppress("UNCHECKED_CAST")
inline fun <reified T> Map<String, InputField<out Any>>.getTyped(key: String): InputField<T> = this[key] as InputField<T>

@Composable
fun ArfcnInputs(
  duplexMode: DuplexMode,
  fields: InputFields,
  enabled: Boolean,
  showLabel: Boolean,
  updateField: (String, String) -> Unit,
) {
  val fieldBand: InputField<Band> = fields.holder.getTyped("band")
  val fieldDlearfcn: InputField<Int> = fields.holder.getTyped("dlearfcn")
  val fieldUlearfcn: InputField<Int> = fields.holder.getTyped("ulearfcn")
//  val fieldPlmn: InputField<String> = fields.holder.getTyped("plmn")

  ArfcnInput(
    arfcn =
      Arfcn(
        band = fieldBand.fromString(fieldBand.value)!!,
        dl = fieldDlearfcn.value.toInt(),
        gpsOffset = null,
      ),
    updateArfcn = {
      updateField("band", it.band.toString())
      updateField("dlearfcn", it.dl.toString())
      updateField(
        "ulearfcn",
        (
          if (DuplexMode.FDD == duplexMode) {
            ("0" + it.dl.toString().filter(Char::isDigit)).toInt() + 18_000
          } else {
            255
          }
        ).toString(),
      )
    },
    bands = Band.entries.filter { it.mode == duplexMode },
    modifier = Modifier,
    showLabel = showLabel,
  )
}
