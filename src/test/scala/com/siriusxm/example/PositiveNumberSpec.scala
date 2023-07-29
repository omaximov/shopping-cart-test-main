package com.siriusxm.example

import munit.ScalaCheckSuite
import org.scalacheck.Prop._

class PositiveNumberSpec extends ScalaCheckSuite {

  property("PositiveNumber[Int] is positive") {
    forAll { n: Int =>
      if (n > 0) PositiveNumber(n).isDefined
      else PositiveNumber(n).isEmpty
    }
  }

  property("PositiveNumber[BigDecimal] is positive") {
    forAll { n: BigDecimal =>
      if (n > 0) PositiveNumber(n).isDefined
      else PositiveNumber(n).isEmpty
    }
  }

}
