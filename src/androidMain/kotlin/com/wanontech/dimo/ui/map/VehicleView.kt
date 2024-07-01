package com.wanontech.dimo.ui.map

import android.content.Context
import android.view.Gravity.CENTER_HORIZONTAL
import android.widget.ImageView
import android.widget.LinearLayout
import com.wanontech.dimo.R
import com.wanontech.dimo.module.VehicleExt

class VehicleView(
  context: Context,
  vehicleExt: VehicleExt,
) : LinearLayout(context) {
  constructor(context: Context) : this(context, VehicleExt.None)

  init {
    orientation = VERTICAL

    // FIXME textview shrunk if no minimum width
    // textview not horizontal centered
    minimumWidth = 200

    addView(VehicleExtView(context, vehicleExt))
    addView(
      ImageView(context).apply {
        setImageResource(R.drawable.tabler_drone)
        layoutParams =
          LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
          ).apply {
            topMargin = 8
            gravity = CENTER_HORIZONTAL
          }
      },
    )
  }
}
