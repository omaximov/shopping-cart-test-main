package com.example

import cats.Semigroup
import cats.Order
import cats.Monoid
import cats.Monad
import io.circe.Encoder
import io.circe.Json
import io.circe.Decoder
import io.circe.HCursor

case class PositiveNumber[T: Order: Monoid] private (val value: T)
object PositiveNumber {
  def apply[T](
      value: T
  )(implicit order: Order[T], monoid: Monoid[T]): Option[PositiveNumber[T]] = {
    if (order.gt(value, monoid.empty)) Some(new PositiveNumber(value))
    else None
  }

  implicit def orderedMonoidPositiveNumber[T](implicit
      order: Order[T],
      monoid: Monoid[T]
  ) =
    new Order[PositiveNumber[T]] with Semigroup[PositiveNumber[T]] {
      override def compare(x: PositiveNumber[T], y: PositiveNumber[T]): Int =
        order.compare(x.value, y.value)

      // we can safely call `new` here, because x and y are positive by construction
      override def combine(
          x: PositiveNumber[T],
          y: PositiveNumber[T]
      ): PositiveNumber[T] = new PositiveNumber(
        monoid.combine(x.value, y.value)
      )

    }

  implicit val decoderBigDecimal: Decoder[PositiveNumber[BigDecimal]] =
    Decoder.decodeBigDecimal.emap(bd =>
      PositiveNumber.apply(bd).toRight("Number is not positive")
    )

}
