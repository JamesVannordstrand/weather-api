package routes.validation

import cats.data.ValidatedNel
import cats.syntax.all._
import org.http4s.ParseFailure

final case class ForecastQuery(latitude: Double, longitude: Double)

object ForecastQuery {

  // public validators (reusable)
  def validateLat(lat: Double): ValidatedNel[String, Double] =
    if (lat >= -90 && lat <= 90) lat.validNel
    else "latitude must be between -90 and 90".invalidNel

  def validateLon(lon: Double): ValidatedNel[String, Double] =
    if (lon >= -180 && lon <= 180) lon.validNel
    else "longitude must be between -180 and 180".invalidNel

  // decode required param + run validator
  private def requiredParamV[T](
    name: String,
    v: Option[ValidatedNel[ParseFailure, T]]
  )(
    validate: T => ValidatedNel[String, T]
  ): ValidatedNel[String, T] =
    v match {
      case None => s"$name: is a required query parameter".invalidNel
      case Some(decoded) =>
        decoded
          .leftMap(_.map(pf => s"$name: ${pf.message}"))
          .andThen(validate)
    }

  // single entry point for routes
  def fromParams(
    vLat: Option[ValidatedNel[ParseFailure, Double]],
    vLon: Option[ValidatedNel[ParseFailure, Double]]
  ): ValidatedNel[String, ForecastQuery] =
    (
      requiredParamV("latitude", vLat)(validateLat),
      requiredParamV("longitude", vLon)(validateLon)
    ).mapN(ForecastQuery(_, _))
}
