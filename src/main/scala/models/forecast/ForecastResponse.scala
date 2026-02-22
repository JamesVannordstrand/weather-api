package models.forecast

import io.circe.Encoder
import io.circe.generic.semiauto._ // derive encoder

final case class ForecastResponse(
  shortForecast: String,
  characterization: TemperatureCharacterization
)

// Companion object
object ForecastResponse {
  implicit val encoder: Encoder[ForecastResponse] = deriveEncoder
}