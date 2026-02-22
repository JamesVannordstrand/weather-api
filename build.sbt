val scala3Version = "3.8.1"

val http4sVersion = "0.23.33"
val circeVersion  = "0.14.14"
val ceVersion     = "3.6.3"
val log4catsVersion = "2.7.1"
val logbackVersion = "1.5.6"

lazy val root = project
  .in(file("."))
  .settings(
    name := "weather-api",
    version := "0.1.0-SNAPSHOT",
    scalaVersion := scala3Version,

    Compile / run / fork := true,

    libraryDependencies ++= Seq(
      // testing
      "org.scalameta" %% "munit" % "1.0.0" % Test,

      // effects
      "org.typelevel" %% "cats-effect" % ceVersion,

      // http4s server + dsl
      "org.http4s" %% "http4s-ember-server" % http4sVersion,
      "org.http4s" %% "http4s-dsl"          % http4sVersion,

      // http4s client (for NWS calls)
      "org.http4s" %% "http4s-ember-client" % http4sVersion,

      // json (circe + http4s integration)
      "org.http4s" %% "http4s-circe"   % http4sVersion,
      "io.circe"   %% "circe-core"     % circeVersion,
      "io.circe"   %% "circe-generic"  % circeVersion,
      "io.circe"   %% "circe-parser"   % circeVersion,

      // logging
      "org.typelevel" %% "log4cats-slf4j"  % log4catsVersion,
      "ch.qos.logback" % "logback-classic" % logbackVersion,
    )
  )
