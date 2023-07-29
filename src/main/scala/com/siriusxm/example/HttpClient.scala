package com.siriusxm.example

import cats.effect.IO
import cats.effect.Resource
import org.http4s.client.Client
import org.http4s.ember.client.EmberClientBuilder

object HttpClient {

  val client: Resource[IO, Client[IO]] = EmberClientBuilder.default[IO].build

}
