package models.forecast

import io.circe.Encoder
import io.circe.generic.semiauto._

final case class ForecastResponse(
  shortForecast: String,
  characterization: TemperatureCharacterization
)

object ForecastResponse {
  implicit val encoder: Encoder[ForecastResponse] = deriveEncoder
}