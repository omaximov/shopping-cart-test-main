package com.siriusxm.example.store

import cats.syntax.all._
import com.siriusxm.example.store.ItemModel._
import com.siriusxm.example.store.Cart
import com.siriusxm.example.store.ItemModel
import com.siriusxm.example.store.ItemServiceIO
import com.siriusxm.example.PositiveNumber

class ItemServiceIOSpec extends munit.CatsEffectSuite {

  test("Retrieves cheerios.") {
    val expected = Item(
      ItemId("Cheerios"),
      PositiveNumber.unsafeApply(BigDecimal(8.43))
    ).some

    assertIO(
      ItemServiceIO.getItem("Cheerios"),
      expected
    )
  }

  test("Retrieves cornflakes.") {
    val expected = Item(
      ItemId("Corn Flakes"),
      PositiveNumber.unsafeApply(BigDecimal(2.52))
    ).some

    assertIO(
      ItemServiceIO.getItem("Corn Flakes"),
      expected
    )
  }
  test("Retrieves frosties.") {
    val expected = Item(
      ItemId("Frosties"),
      PositiveNumber.unsafeApply(BigDecimal(4.99))
    ).some

    assertIO(
      ItemServiceIO.getItem("Frosties"),
      expected
    )
  }

  test("Retrieves shreddies") {
    val expected = Item(
      ItemId("Shreddies"),
      PositiveNumber.unsafeApply(BigDecimal(4.68))
    ).some

    assertIO(
      ItemServiceIO.getItem("Shreddies"),
      expected
    )
  }

  test("Retrieves weetabix") {
    val expected = Item(
      ItemId("Weetabix"),
      PositiveNumber.unsafeApply(BigDecimal(9.98))
    ).some

    assertIO(
      ItemServiceIO.getItem("Weetabix"),
      expected
    )
  }

  test("Retrieves nothing, on non-existent key") {
    assertIO(ItemServiceIO.getItem(""), None) *>
      assertIO(ItemServiceIO.getItem("asdf"), None) *>
      assertIO(ItemServiceIO.getItem("123"), None)
  }

}
