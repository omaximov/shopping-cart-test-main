// package com.example

// import cats.effect._
// import io.circe._
// import org.http4s._
// import org.http4s.circe._
// import io.circe.generic.semiauto._
// import org.http4s.dsl.io._
// import org.http4s.implicits._
// import com.example.HttpClient.HttpResult

// object ItemModel {

//   case class SKU(id: String)

//   case class Item(
//       sku: SKU,
//       title: String,
//       price: PositiveNumber[BigDecimal]
//   )
//   object Item {
//     implicit val decoder: Decoder[Item] = new Decoder[Item] {
//       override def apply(c: HCursor): Decoder.Result[Item] =
//         for {
//           title <- c.downField("title").as[String]
//           price <- c.downField("price").as[PositiveNumber[BigDecimal]]
//         } yield Item(
//           sku = SKU(title),
//           title = title,
//           price = price
//         )
//     }
//   }

//   val getCheerios: IO[HttpResult] =
//     fetchItem(
//       Request[IO](
//         method = Method.GET,
//         uri =
//           uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/cheerios.json"
//       )
//     )

//   val getCornflakes: IO[Option[Item]] = fetchItem(
//     Request[IO](
//       method = Method.GET,
//       uri =
//         uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/cornflakes.json"
//     )
//   )

//   val getFrosties: IO[Option[Item]] =
//     fetchItem(
//       Request[IO](
//         method = Method.GET,
//         uri =
//           uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/frosties.json"
//       )
//     )

//   val getShreddies: IO[Option[Item]] =
//     fetchItem(
//       Request[IO](
//         method = Method.GET,
//         uri =
//           uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/shreddies.json"
//       )
//     )

//   val getWeetabix: IO[Option[Item]] =
//     fetchItem(
//       Request[IO](
//         method = Method.GET,
//         uri =
//           uri"https://raw.githubusercontent.com/mattjanks16/shopping-cart-test-data/main/weetabix.json"
//       )
//     )

//   private def fetchItem(request: Request[IO]): IO[HttpResult[Item]] =
//     HttpClient.client
//       .use(_.expect(request)(jsonOf[IO, Item]))
//       .map(Right(_))
//       .recover { case df: DecodeFailure =>
//         Left(HttpClient.HttpRequestError.DecodeError(df.message))
//       }.recover {}

// }
