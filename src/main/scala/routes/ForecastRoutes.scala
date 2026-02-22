package routes

import cats.effect.IO // IO monad
import org.http4s._ // http classes
import org.http4s.dsl.io._ // http syntax
import org.http4s.dsl.impl.OptionalValidatingQueryParamDecoderMatcher // query param decoder
import io.circe.syntax._ // JSON encoding for errors
import org.http4s.circe.CirceEntityCodec.circeEntityEncoder // encoder JSON to Entity
import io.circe.Json // JSON
import models.nws.CoordinatesNotSupported // Custom Errors
import org.typelevel.log4cats.LoggerFactory //
import logging.Logging.given // shared logger
import services.ForecastService // business logic
import routes.validation.ForecastQuery // query parameter validation

class ForecastRoutes(service: ForecastService) {
  private val log = LoggerFactory[IO].getLogger

  // Define query param matchers for latitude and longitude, which will handle parsing and validation of these params
  // NOTE: could move these into a separate object if we have more routes that need to parse lat/lon params
  // NOTE: would rather do this another way, using optional was not the right way
  object LatParam extends OptionalValidatingQueryParamDecoderMatcher[Double]("latitude")
  object LonParam extends OptionalValidatingQueryParamDecoderMatcher[Double]("longitude")

  // Helper to return 400 with JSON error message
  // NOTE: could move into shared util
  // NOTE: should probably use a case class and add encoder there for errors
  private def badRequestJson(msg: String): IO[Response[IO]] =
    BadRequest(Map("error" -> msg).asJson)

  // Defines each route
  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    // forecast routes with query param decoder matchers
    case GET -> Root / "forecast" :? LatParam(vLat) +& LonParam(vLon) =>
      // Validate and parse query params into a ForecastQuery case class, which will handle any validation errors
      ForecastQuery.fromParams(vLat, vLon).fold(
        // If query params are invalid, return 400 with error message
        // utilize badRequestJson helper for 400 responses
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
