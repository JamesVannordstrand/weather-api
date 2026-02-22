package routes

import cats.effect.IO
import org.http4s.HttpRoutes
import org.http4s.dsl.io._

object InternalRoutes {

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case GET -> Root / "health" =>
      Ok("ok")
  }
}