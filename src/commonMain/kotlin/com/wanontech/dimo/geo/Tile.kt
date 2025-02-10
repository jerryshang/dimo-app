package com.wanontech.dimo.geo

import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_grid_type_hexagon
import com.wanontech.dimo.resources.enum_grid_type_square

data class TileDef(
  val center: Location,
  val size: Double,
)

sealed interface Tile {
  val center: Location
  val vertices: List<Location>
}

enum class GridType {
  Square,
  Hexagon,
  ;

  companion object {
    fun of(name: String?) = entries.firstOrNull { it.name == name } ?: Square
  }

  fun stringRes() =
    when (this) {
      Square -> Res.string.enum_grid_type_square
      Hexagon -> Res.string.enum_grid_type_hexagon
    }
}
