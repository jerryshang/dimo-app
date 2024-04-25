package com.wanontech.dimo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.amap.api.maps.MapsInitializer
import com.wanontech.dimo.ui.App

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // amap
    MapsInitializer.updatePrivacyShow(applicationContext, true, true)
    MapsInitializer.updatePrivacyAgree(applicationContext, true)

    setContent {
      App((application as DimoApp).viewModel, savedInstanceState)
    }
  }
}
