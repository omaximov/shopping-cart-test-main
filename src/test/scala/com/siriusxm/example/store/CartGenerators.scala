package com.siriusxm.example.store

import cats.syntax.all._
import com.siriusxm.example.PositiveNumber
import com.siriusxm.example.PositiveNumberGenerators._
import com.siriusxm.example.store.Cart
import com.siriusxm.example.store.ItemModel
import com.siriusxm.example.store.ItemModel.Item
import com.siriusxm.example.store.ItemModel.ItemId
import org.scalacheck.Arbitrary
import org.scalacheck.Gen

import java.math.MathContext

object CartGenerators {

  case class Items(
      cheerios: Item,
      cornFlakes: Item,
      frosties: Item,
      shreddies: Item,
      weetabix: Item
  ) {
    def get(key: String): Option[Item] =
      key match {
        case "Cheerios"    => cheerios.some
        case "Corn Flakes" => cornFlakes.some
        case "Frosties"    => frosties.some
        case "Shreddies"   => shreddies.some
        case "Weetabix"    => weetabix.some
        case _             => None

      }
  }

  implicit val genAllItems: Gen[Items] =
    for {
      cheerioPrice <- generatePositiveBigDecimal
      cornFlakePrice <- generatePositiveBigDecimal
      frostiePrice <- generatePositiveBigDecimal
      shreddiesPrice <- generatePositiveBigDecimal
      weetabixPrice <- generatePositiveBigDecimal
    } yield Items(
      cheerios = Item(
        ItemId("Cheerios"),
        cheerioPrice
      ),
      cornFlakes = Item(
        ItemId("Corn Flakes"),
        cornFlakePrice
      ),
      frosties = Item(
        ItemId("Frosties"),
        frostiePrice
      ),
      shreddies = Item(
        ItemId("Shreddies"),
        shreddiesPrice
      ),
      weetabix = Item(ItemId("Weetabix"), weetabixPrice)
    )

  implicit val genItemId: Gen[ItemId] =
    Gen
      .oneOf(
        List(
          "Cheerios",
          "Corn Flakes",
          "Frosties",
          "Shreddies",
          "Weetabix"
        ).map(ItemId.apply)
      )

  implicit val genItem: Gen[Item] =
    for {
      id <- genItemId
      price <- generatePositiveBigDecimal
    } yield Item(id, price)

  implicit val genCartTuple: Gen[(ItemId, PositiveNumber[Int])] =
    for {
      id <- genItemId
      quantity <- generatePositiveInt
    } yield (id, quantity)

  implicit val genCart: Gen[Cart] =
    Gen.mapOf(genCartTuple).map(Cart)

  implicit val arbCart: Arbitrary[Cart] = Arbitrary(genCart)
  implicit val arbItemId: Arbitrary[ItemId] = Arbitrary(genItemId)
  implicit val arbPositiveInt: Arbitrary[PositiveNumber[Int]] = Arbitrary(
    generatePositiveInt
  )
  implicit val arbPositiveBigDecimal: Arbitrary[PositiveNumber[BigDecimal]] =
    Arbitrary(generatePositiveBigDecimal)
  implicit val arbItems: Arbitrary[Items] = Arbitrary(genAllItems)
}
