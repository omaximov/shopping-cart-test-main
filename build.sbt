ThisBuild / organization := "com.siriusxm"
ThisBuild / scalaVersion := "2.13.5"

val circeVersion = "0.14.1"
val http4sVersion = "0.23.23"

lazy val root = (project in file(".")).settings(
  name := "cats-effect-3-quick-start",
  libraryDependencies ++= Seq(
    compilerPlugin("com.olegpy" %% "better-monadic-for" % "0.3.1"),
    "org.scalacheck" %% "scalacheck" % "1.14.1" % Test,
    "org.scalameta" %% "munit" % "0.7.29" % Test,
    "org.scalameta" %% "munit-scalacheck" % "0.7.29" % Test,
    "org.typelevel" %% "cats-core" % "2.9.0",
    "org.typelevel" %% "cats-effect" % "3.3.12",
    "org.typelevel" %% "cats-effect-kernel" % "3.3.12",
    "org.typelevel" %% "cats-effect-std" % "3.3.12",
    "org.typelevel" %% "munit-cats-effect-3" % "1.0.7" % Test,
    "io.circe" %% "circe-core" % circeVersion,
    "io.circe" %% "circe-generic" % circeVersion,
    "io.circe" %% "circe-parser" % circeVersion,
    "org.http4s" %% "http4s-circe" % http4sVersion,
    "org.http4s" %% "http4s-dsl" % http4sVersion,
    "org.http4s" %% "http4s-ember-client" % http4sVersion
  )
)
