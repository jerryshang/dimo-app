package com.wanontech.dimo.ui

import com.wanontech.dimo.board.Operator
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_operator_china_broadnet
import com.wanontech.dimo.resources.enum_operator_china_mobile
import com.wanontech.dimo.resources.enum_operator_china_telecom
import com.wanontech.dimo.resources.enum_operator_china_unicom
import com.wanontech.dimo.resources.enum_unknown

fun Operator.stringRes() =
  when (this) {
    Operator.ChinaMobile -> Res.string.enum_operator_china_mobile
    Operator.ChinaUnicom -> Res.string.enum_operator_china_unicom
    Operator.ChinaTelecom -> Res.string.enum_operator_china_telecom
    Operator.ChinaBroadnet -> Res.string.enum_operator_china_broadnet
    Operator.Unknown -> Res.string.enum_unknown
  }
