package com.example

import cats.effect.IOApp
import cats.effect.IO
import org.http4s.Request
import org.http4s.implicits._
import org.http4s.circe._
import org.http4s.ParseFailure
import io.circe.ParsingFailure
import org.http4s.MalformedMessageBodyFailure
object Main extends IOApp.Simple {
  def run: IO[Unit] =
    HttpClient.client
      .use(foo =>
        foo
          .expect[Int](Request[IO](uri = uri"http://www.oren.fun/"))(
            jsonOf[IO, Int]
          )
          .recover { case pf: MalformedMessageBodyFailure =>
            69
          }
      )
      .flatMap(IO.println)
}
