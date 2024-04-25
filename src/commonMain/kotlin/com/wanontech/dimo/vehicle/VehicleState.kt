package com.wanontech.dimo.vehicle

sealed class VehicleState {
  data object Inactive : VehicleState() {
    override fun toString(): String = "INACTIVE"
  }

  class Active(val location: Location = Location.Unknown) : VehicleState() {
    override fun toString(): String = "ACTIVE: loc: $location"
  }
}
