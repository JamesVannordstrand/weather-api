package routes

import cats.effect.IO
import cats.syntax.all._
import cats.data.ValidatedNel
import org.http4s._
import org.http4s.dsl.io._
import org.http4s.dsl.impl.OptionalValidatingQueryParamDecoderMatcher
import org.http4s.circe._
import org.http4s.ParseFailure
import io.circe.syntax._
import services.ForecastService
import org.http4s.client.Client
import org.http4s.circe.CirceEntityCodec.circeEntityEncoder
import org.http4s.client._
import io.circe.Json
import models.nws.CoordinatesNotSupported
import org.typelevel.log4cats.LoggerFactory
import logging.Logging.given
import routes.validation.ForecastQuery

class ForecastRoutes(service: ForecastService) {
  private val log = LoggerFactory[IO].getLogger

  // Define query param matchers for latitude and longitude, which will handle parsing and validation of these params
  // NOTE: could move these into a separate object if we have more routes that need to parse lat/lon params
  object LatParam extends OptionalValidatingQueryParamDecoderMatcher[Double]("latitude")
  object LonParam extends OptionalValidatingQueryParamDecoderMatcher[Double]("longitude")

  // Helper to return 400 with JSON error message
  // NOTE: could move into shared util 
  private def badRequestJson(msg: String): IO[Response[IO]] =
    BadRequest(Map("error" -> msg).asJson)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case GET -> Root / "forecast" :? LatParam(vLat) +& LonParam(vLon) =>
      // Validate and parse query params into a ForecastQuery case class, which will handle any validation errors
      ForecastQuery.fromParams(vLat, vLon).fold(
        // If query params are invalid, return 400 with error message
        errs => badRequestJson(errs.toList.mkString("; ")),
        // If query params are valid, call the service to get the forecast
        params =>
          service.getTodaysForecast(params.latitude, params.longitude)
            // If successful, return 200 with the forecast JSON
            .flatMap(Ok(_))
            // If there's an error, log it and return appropriate error response
            .handleErrorWith {
              case e: CoordinatesNotSupported =>
                log.info(e.getMessage()) *> badRequestJson(e.getMessage())
              case e =>
                log.error(e)(s"Forecast lookup failed lat=${params.latitude} lon=${params.longitude}") *>
                  InternalServerError(Json.obj("error" -> "Failed to retrieve forecast".asJson))
            }
      )
  }
}
