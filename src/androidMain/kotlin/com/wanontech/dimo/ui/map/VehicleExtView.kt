package com.wanontech.dimo.ui.map

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity.CENTER_HORIZONTAL
import android.widget.LinearLayout
import android.widget.TextView
import com.wanontech.dimo.R
import com.wanontech.dimo.module.VehicleExt

class VehicleExtView(
  context: Context,
  private val vehicleExt: VehicleExt,
) : LinearLayout(context) {
  constructor(context: Context) : this(context, VehicleExt.None)

  init {
    val layout =
      LinearLayout(context).apply {
        orientation = VERTICAL
        background =
          GradientDrawable().apply {
            setColor(0x80000000.toInt())
            cornerRadius = 12f
          }
        setPadding(16, 8, 16, 8)
        layoutParams =
          LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
          ).apply {
            gravity = CENTER_HORIZONTAL
          }
      }

    val tvHeight =
      TextView(context).apply {
        val h = "%.1f".format(vehicleExt.height)
        text = context.getString(R.string.label_vehicle_height, h)
        setTextColor(0xFFFFFFFF.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
      }

    layout.addView(tvHeight)

    addView(layout)
  }
}
