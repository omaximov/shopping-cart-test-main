package com.siriusxm.example.store

import com.siriusxm.example.PositiveNumber
import io.circe._
import io.circe.generic.semiauto._

object ItemModel {

  // Outside of this package, the only way to get create an
  // ItemId is by receiving it in a response from `ItemService`
  sealed abstract case class ItemId private[store] (id: String)
  private[store] object ItemId {
    def apply(id: String) = new ItemId(id) {}
  }

  // Items are identified by strings, rather than an ADT,
  // because I assumed that the inventory may grow.
  case class Item(
      id: ItemId,
      price: PositiveNumber[BigDecimal]
  )
  object Item {
    implicit val decoder: Decoder[Item] = new Decoder[Item] {
      override def apply(c: HCursor): Decoder.Result[Item] =
        for {
          title <- c.downField("title").as[String]
          price <- c.downField("price").as[PositiveNumber[BigDecimal]]
        } yield Item(ItemId(title), price)

    }
  }

}
