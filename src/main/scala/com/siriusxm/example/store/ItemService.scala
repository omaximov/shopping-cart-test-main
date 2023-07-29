package com.siriusxm.example.store

import com.siriusxm.example.store.ItemModel.Item
import com.siriusxm.example.store.ItemModel

trait ItemService[F[_]] {
  def getItem(itemName: String): F[Option[Item]]
}
