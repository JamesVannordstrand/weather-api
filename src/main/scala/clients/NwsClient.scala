package clients

import cats.effect._
import cats.syntax.all._
import org.http4s._
import org.http4s.client.Client
import org.http4s.circe._
import org.http4s.circe.CirceEntityCodec.circeEntityDecoder
import org.typelevel.ci.CIStringSyntax
import models.nws.PointsResponse
import models.nws.ForecastResponse
import models.nws.CoordinatesNotSupported

object NwsClient {

  // Common headers for API requests
  private val baseHeaders = Headers(
    Header.Raw(ci"User-Agent", "weather-api")
  )

  // Get the /points response given lat/lon coordinates, which includes the forecast URL
  // NOTE: Could return Either instead of raising errors, but for simplicity I just raise errors here and handle them in the routes layer 
  def getPoints(client: Client[IO], lat: Double, lon: Double): IO[PointsResponse] = {
    for {
      url <- Uri.fromString(s"https://api.weather.gov/points/$lat,$lon").liftTo[IO]
      req = Request[IO](Method.GET, url).withHeaders(baseHeaders)
      response <- client.run(req).use { resp =>
        resp.status match {
          case Status.Ok       => resp.as[PointsResponse]
          case Status.NotFound => IO.raiseError(new CoordinatesNotSupported(lat, lon))
          case s               => IO.raiseError(new RuntimeException(s"NWS /points call failed with status ${s.code}"))
        }
      }
    } yield response
  }
  
  // Get the forecast response given a forecast URL
  // NOTE: Could return Either instead of raising errors, but for simplicity I just raise errors here and handle them in the routes layer 
  def getForecast(client: Client[IO], forecastUrl: Uri): IO[ForecastResponse] = {
    val req = Request[IO](Method.GET, forecastUrl).withHeaders(baseHeaders)

    client.run(req).use { resp =>
      resp.status match {
        case Status.Ok => resp.as[ForecastResponse]
        case s         => IO.raiseError(new RuntimeException(s"NWS forecast call failed with status ${s.code}"))
      }
    }
  }
}
