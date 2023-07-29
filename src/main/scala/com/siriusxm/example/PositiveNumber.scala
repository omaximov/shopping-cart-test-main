package com.siriusxm.example

import cats.syntax.all._
import cats.Monoid
import cats.Order
import cats.Semigroup
import io.circe.Decoder

sealed abstract case class PositiveNumber[T: Numeric] private (val value: T)

object PositiveNumber {
  def apply[T](
      value: T
  )(implicit numeric: Numeric[T]): Option[PositiveNumber[T]] = {
    if (numeric.gt(value, numeric.zero)) (new PositiveNumber(value) {}).some
    else None
  }

  def unsafeApply[T: Numeric](
      value: T
  ): PositiveNumber[T] = new PositiveNumber[T](value) {}

  implicit def decoder[T](implicit
      innerDecoder: Decoder[T],
      numeric: Numeric[T]
  ): Decoder[PositiveNumber[T]] =
    innerDecoder.emap(t =>
      PositiveNumber.apply(t).toRight("Value is not positive")
    )

}
