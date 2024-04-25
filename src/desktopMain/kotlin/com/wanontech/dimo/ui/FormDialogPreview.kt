package com.wanontech.dimo.ui

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
@Preview
fun FormDialogPreview() {
  FormDialog("title", "old", {}, {}, {}) {
      _, _ ->
    Text("text1")
    Text("text2")
    Text("text3")
  }
}
