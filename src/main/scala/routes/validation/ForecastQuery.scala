package routes.validation

import cats.data.ValidatedNel
import cats.syntax.all._
import org.http4s.ParseFailure

// NOTE: Not a fan of how I did this

// forecast query data
final case class ForecastQuery(latitude: Double, longitude: Double)

// forecast query companion object with validation
object ForecastQuery {
  // Validate lat range
  def validateLat(lat: Double): ValidatedNel[String, Double] =
    if (lat >= -90 && lat <= 90) lat.validNel
    else "latitude must be between -90 and 90".invalidNel

  // Validate lon range
  def validateLon(lon: Double): ValidatedNel[String, Double] =
    if (lon >= -180 && lon <= 180) lon.validNel
    else "longitude must be between -180 and 180".invalidNel

  // decode required param + run validator
  // ensures it exists
  // ensures it decoded correctly
  // runs domain additional validators
  private def requiredParamV[T](
    name: String,
    v: Option[ValidatedNel[ParseFailure, T]]
  )(
    validate: T => ValidatedNel[String, T]
  ): ValidatedNel[String, T] =
    v match {
      // missing
      case None => s"$name: is a required query parameter".invalidNel
      // exists
      case Some(decoded: ValidatedNel[ParseFailure, T]) =>
        decoded
          // transforms decoding errors into nicer error message
          .leftMap(_.map(pf => s"$name: ${pf.message}"))
          // if decoding success runs these validators
          // if decoding failed skips validation and keeps the errors
          .andThen(validate)
    }

  // “Validate latitude and longitude independently.
  // If both are good, build a ForecastQuery.
  // If not, return all validation errors.”
  def fromParams(
    vLat: Option[ValidatedNel[ParseFailure, Double]],
    vLon: Option[ValidatedNel[ParseFailure, Double]]
  ): ValidatedNel[String, ForecastQuery] =
    // required check and range check both values, returns tuple
    (
      requiredParamV("latitude", vLat)(validateLat),
      requiredParamV("longitude", vLon)(validateLon)
    )
      // mapN comes from cats.syntax.all._ and works on tuples of Validated
      // if both are valid build a forecastQuery
      // if one or both fail accumulate all errors
      .mapN(ForecastQuery(_, _))
}
