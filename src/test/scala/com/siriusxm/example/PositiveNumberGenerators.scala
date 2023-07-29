package com.siriusxm.example

import org.scalacheck.Gen

object PositiveNumberGenerators {
  implicit val generatePositiveInt =
    Gen.posNum[Int].map(int => PositiveNumber(int).get)

  implicit val generatePositiveBigDecimal =
    Gen
      .posNum[BigDecimal]
      .map(num =>
        PositiveNumber.unsafeApply(
          num.setScale(2, scala.math.BigDecimal.RoundingMode.HALF_UP)
        )
      )
}
