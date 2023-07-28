// package com.example

// import cats.implicits._
// import com.example.ItemModel
// import com.example.ItemModel.Item
// import com.example.ItemModel.SKU
// import com.example.ItemService
// import com.example.PositiveNumber._
// import cats.effect.IO
// import cats.Traverse
// import cats.Foldable

// //Store an item by SKU so that prices don't get stale
// final case class Cart(
//     items: Map[SKU, PositiveNumber[Int]]
// ) {
//   def computeSubtotal(priceGetter: SKU => IO[BigDecimal]): IO[BigDecimal] =
//     items.toList.foldM(BigDecimal(0)) { case (runningTotal, (sku, quantity)) =>
//       priceGetter(sku)
//         .map(price => (price * quantity.value) + runningTotal)
//     }

//   def computeTaxes(subtotal: BigDecimal): BigDecimal =
//     subtotal * BigDecimal(0.125)

//   // Use caution when calling this-- it will perform lookups. If you've already
//   // got your item prices in scope, consider the pure version.
//   def getTaxesWithLookup(priceGetter: SKU => IO[BigDecimal]): IO[BigDecimal] =
//     computeSubtotal(priceGetter).map(computeTaxes)

//   def totalPayable(priceGetter: SKU => IO[BigDecimal]): IO[BigDecimal] =
//     computeSubtotal(priceGetter).map(subtotal =>
//       computeTaxes(subtotal) + subtotal
//     )

//   // This uses `updatedWith` so that if the `quantity` parameter
//   // reduces the item's total quantity to 0 or less, it is removed from the cart.
//   def addToCart(sku: SKU, quantity: Int): Cart =
//     this.copy(
//       items = items.updatedWith(sku)(maybeCurrentValue =>
//         maybeCurrentValue.fold(
//           PositiveNumber(quantity)
//         )(currentValue => PositiveNumber(currentValue.value + quantity))
//       )
//     )

// }
