package models.nws

// JSON decoding with Circe
import io.circe.Decoder
import io.circe.generic.semiauto._ // deriveDecoder

final case class ForecastResponse(
  properties: ForecastProperties
)

final case class ForecastProperties(
  periods: List[ForecastPeriod]
)

final case class ForecastPeriod(
  startTime: String,
  isDaytime: Boolean,
  temperature: Int,
  temperatureUnit: String,
  shortForecast: String
)

object ForecastResponse {
  implicit val periodDecoder: Decoder[ForecastPeriod] = deriveDecoder
  implicit val propertiesDecoder: Decoder[ForecastProperties] = deriveDecoder
  implicit val decoder: Decoder[ForecastResponse] = deriveDecoder
}