package models.forecast

import io.circe.Encoder
import io.circe.syntax._

sealed trait TemperatureCharacterization

object TemperatureCharacterization {

  case object Hot extends TemperatureCharacterization
  case object Moderate extends TemperatureCharacterization
  case object Cold extends TemperatureCharacterization
  case object Unknown extends TemperatureCharacterization

  implicit val encoder: Encoder[TemperatureCharacterization] =
    Encoder.encodeString.contramap {
      case Hot      => "Hot"
      case Moderate => "Moderate"
      case Cold     => "Cold"
      case Unknown  => "Unknown"
    }
}
