package models.forecast

import io.circe.Encoder

// sealed can only be extended in this file
sealed trait TemperatureCharacterization

// Companion object
object TemperatureCharacterization {

  // define temp characterizations
  // NOTE: should have used an enum
  case object Hot extends TemperatureCharacterization
  case object Moderate extends TemperatureCharacterization
  case object Cold extends TemperatureCharacterization
  case object Unknown extends TemperatureCharacterization

  // convert temp characterization to strings during encoding
  implicit val encoder: Encoder[TemperatureCharacterization] =
    Encoder.encodeString.contramap {
      case Hot      => "Hot"
      case Moderate => "Moderate"
      case Cold     => "Cold"
      case Unknown  => "Unknown"
    }
}
