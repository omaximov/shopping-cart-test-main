package com.siriusxm.example.store

import cats.effect.IO
import cats.syntax.all._
import com.siriusxm.example.HttpClient
import com.siriusxm.example.store.ItemModel.Item
import org.http4s.Method
import org.http4s.Request
import org.http4s.circe._
import org.http4s.implicits._
import com.siriusxm.example.store.ItemModel

object ItemServiceIO extends ItemService[IO] {

  // In practice, this would be implemented by passing a parameter along
  // to find the item in some datastore/api. But for the sake of this problem
  // I don't have such a thing.

  // I opted to match on a string to direct the
  // API call, and the wildcard match is meant to simulate the
  // result from looking up an item that does not exist
  def getItem(itemName: String): IO[Option[Item]] =
    itemName match {
      case "Cheerios"    => getCheerios.map(_.some)
      case "Corn Flakes" => getCornflakes.map(_.some)
      case "Frosties"    => getFrosties.map(_.some)
      case "Shreddies"   => getShreddies.map(_.some)
      case "Weetabix"    => getWeetabix.map(_.some)
      case _             => IO(None)
    }

  private val getCheerios: IO[Item] =
    fetchItem(
      Request[IO](
        method = Method.GET,
        uri =
          uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/cheerios.json"
      )
    )

  private val getCornflakes: IO[Item] = fetchItem(
    Request[IO](
      method = Method.GET,
      uri =
        uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/cornflakes.json"
    )
  )

  private val getFrosties: IO[Item] =
    fetchItem(
      Request[IO](
        method = Method.GET,
        uri =
          uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/frosties.json"
      )
    )

  private val getShreddies: IO[Item] =
    fetchItem(
      Request[IO](
        method = Method.GET,
        uri =
          uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/shreddies.json"
      )
    )

  private val getWeetabix: IO[Item] =
    fetchItem(
      Request[IO](
        method = Method.GET,
        uri =
          uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/weetabix.json"
      )
    )

  private def fetchItem(request: Request[IO]): IO[Item] =
    HttpClient.client
      .use(
        _.expect[Item](request)(jsonOf[IO, Item])
      )

}
