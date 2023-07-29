package com.siriusxm.example.store

import cats.Monad
import cats.effect.IO
import cats.syntax.all._
import com.siriusxm.example.store.ItemModel
import com.siriusxm.example.store.ItemModel.Item
import com.siriusxm.example.store.ItemModel.ItemId
import com.siriusxm.example.store.ItemService
import com.siriusxm.example.PositiveNumber

//Stores the items by an ID, rather than with the price.
//That way, if the price changes in some datastore,
//the computed totals will reflect that by looking up the latest values
final case class Cart(
    items: Map[ItemId, PositiveNumber[Int]]
) {

  def computeSubtotal[F[_]](implicit
      itemService: ItemService[F],
      ev: Monad[F]
  ): F[BigDecimal] =
    items.toList.foldM(
      BigDecimal(0).setScale(2, BigDecimal.RoundingMode.HALF_UP)
    ) { case (accumulatedTotal, (id, quantity)) =>
      itemService
        .getItem(id.id)
        .map(
          _.fold(accumulatedTotal)(item =>
            (item.price.value * quantity.value) + accumulatedTotal
          )
        )
    }

  def computeTax[F[_]](implicit
      itemService: ItemService[F],
      ev: Monad[F]
  ): F[BigDecimal] =
    computeSubtotal
      .map(_ * BigDecimal(0.125))
      .map(_.setScale(2, BigDecimal.RoundingMode.HALF_UP))

  def computeTotal[F[_]](implicit
      itemService: ItemService[F],
      ev: Monad[F]
  ): F[BigDecimal] =
    computeSubtotal.map(subtotal =>
      ((subtotal * BigDecimal(0.125)) + subtotal)
        .setScale(2, BigDecimal.RoundingMode.HALF_UP)
    )

  def addToCart[F[_]](sku: String, quantity: Int)(implicit
      itemService: ItemService[F],
      ev: Monad[F]
  ): F[Cart] =
    itemService
      .getItem(sku)
      .map(
        _.fold(this)(item =>
          this.copy(
            items = items.updatedWith(item.id)(
              _.fold(
                PositiveNumber(quantity)
              )(currentQuantity =>
                PositiveNumber(currentQuantity.value + quantity)
              )
            )
          )
        )
      )

}
