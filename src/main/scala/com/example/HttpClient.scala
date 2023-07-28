package com.example

import cats.effect.Resource
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.client.Client
import cats.effect.IO
import org.http4s.Request
import org.http4s.Method

object HttpClient {

  val client: Resource[IO, Client[IO]] = EmberClientBuilder.default[IO].build

  // Quick mockup
  sealed trait HttpRequestError

  object HttpRequestError {
    case object MalformedUri extends HttpRequestError
    case object NotFound extends HttpRequestError
    case class DecodeError(message: String) extends HttpRequestError
  }
type HttpResult[T] = Either[HttpRequestError, T]

}
