package com.wanontech.helper

import com.wanontech.dimo.domain.Location

data class Square(
  val center: Location,
  val vertices: List<Location>,
)
