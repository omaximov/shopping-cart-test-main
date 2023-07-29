package com.siriusxm.example.store

import cats.Id
import cats.Monad
import cats.syntax.all._
import com.siriusxm.example.PositiveNumber
import com.siriusxm.example.store.Cart
import com.siriusxm.example.store.CartGenerators
import com.siriusxm.example.store.ItemModel
import com.siriusxm.example.store.ItemModel.ItemId
import com.siriusxm.example.store.ItemService
import munit.ScalaCheckSuite
import org.scalacheck.Arbitrary
import org.scalacheck.Gen
import org.scalacheck.Prop._

import CartGenerators._
import munit.FunSuite
import munit.CatsEffectSuite

class CartSpec extends CatsEffectSuite with ScalaCheckSuite {

  val emptyCart = Cart(Map.empty)

  def itemService(items: Items) =
    new ItemService[Id] {
      override def getItem(itemName: String): Id[Option[ItemModel.Item]] =
        itemName match {
          case "Cheerios"    => items.cheerios.some
          case "Corn Flakes" => items.cornFlakes.some
          case "Frosties"    => items.frosties.some
          case "Shreddies"   => items.shreddies.some
          case "Weetabix"    => items.weetabix.some
          case _             => None
        }

    }

  // Generates random prices for the items for each test.

  property(
    "addToCart with negative quantities removes items from the cart"
  ) {
    forAll {
      (
          cart: Cart,
          updateQuantity: PositiveNumber[Int],
          itemId: ItemId,
          items: Items
      ) =>
        val newCart =
          cart.addToCart[Id](itemId.id, updateQuantity.value * -1)(
            itemService(items),
            Monad[Id]
          )
        cart.items
          .get(itemId)
          .forall(oldQuantity =>
            newCart.items
              .get(itemId)
              .fold(
                updateQuantity.value >= oldQuantity.value
              )(newQuantity =>
                newQuantity.value == oldQuantity.value - updateQuantity.value
              )
          )
    }
  }

  property("addToCart with positive numbers adds keys to the cart") {
    forAll {
      (
          cart: Cart,
          quantity: PositiveNumber[Int],
          itemId: ItemId,
          items: Items
      ) =>
        val newCart = cart
          .addToCart[Id](itemId.id, quantity.value)(
            itemService(items),
            Monad[Id]
          )
        newCart.items.size >= cart.items.size
    }
  }

  property("addToCart with positive numbers adds values to the cart") {
    forAll {
      (
          cart: Cart,
          quantity: PositiveNumber[Int],
          itemId: ItemId,
          items: Items
      ) =>
        val newCart = cart
          .addToCart[Id](itemId.id, quantity.value)(
            itemService(items),
            Monad[Id]
          )

        newCart.items.forall { case (newItemId, newQuantity) =>
          cart.items
            .get(newItemId)
            .forall(oldQuantity => oldQuantity.value <= newQuantity.value)
        }
    }
  }

  property("Cart can be reproduced by adding its items to a different Cart") {
    forAll { (cart: Cart, items: Items) =>
      val recreatedCart = cart.items.foldLeft(
        Map.empty[String, Int]
      ) { case (accumMap, (itemId, quantityInCart)) =>
        accumMap.updatedWith(itemId.id)(
          _.fold(
            Some(quantityInCart.value)
          )(quantityInMap => Some(quantityInMap + quantityInCart.value))
        )
      }
      val cartBuildByAddToCart = recreatedCart.foldLeft(
        Cart(Map.empty)
      ) { case (accumCart, (id, quantity)) =>
        accumCart.addToCart(id, quantity)(itemService(items), Monad[Id])
      }
    }
  }

  property("Subtotal plus tax is always equal to total") {
    forAll { (cart: Cart, items: Items) =>
      implicit val service = itemService(items)
      cart.computeSubtotal[Id] + cart.computeTax[Id] ==
        cart.computeTotal[Id]
    }
  }

  property("Cart can compute subtotal") {
    forAll { (cart: Cart, items: Items) =>
      val expectedTotal = cart.items.foldLeft(
        BigDecimal(0)
      )({ case (runningTotal, (itemId, quantity)) =>
        runningTotal + (items
          .get(itemId.id)
          .fold(BigDecimal(0))(
            _.price.value * quantity.value
          ))
      })

      expectedTotal == cart.computeSubtotal(itemService(items), Monad[Id])
    }
  }

  property("Cart can compute tax") {
    forAll { (cart: Cart, items: Items) =>
      val expectedTotal = cart.items.foldLeft(
        BigDecimal(0).setScale(2, BigDecimal.RoundingMode.HALF_UP)
      )({ case (runningTotal, (itemId, quantity)) =>
        runningTotal + items
          .get(itemId.id)
          .fold(BigDecimal(0))(_.price.value * quantity.value)
      })

      val expectedTax = (expectedTotal * BigDecimal(0.125)).setScale(
        2,
        BigDecimal.RoundingMode.HALF_UP
      )

      expectedTax == cart.computeTax(itemService(items), Monad[Id])

    }

  }
  test("Composing addToCart, computeSubtotal, computeTaxes") {
    implicit val realService = ItemServiceIO
    val testCart =
      emptyCart
        .addToCart("Weetabix", 1)
        .flatMap(_.addToCart("Corn Flakes", 2))

    assertIO(testCart.flatMap(_.computeSubtotal), BigDecimal(15.02))
    assertIO(testCart.flatMap(_.computeTax), BigDecimal(1.88))
    assertIO(testCart.flatMap(_.computeTotal), BigDecimal(16.90))
  }

}
