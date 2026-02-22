package models.nws

// JSON decoding with Circe
import cats.syntax.either._ // leftMap
import io.circe.Decoder
import io.circe.generic.semiauto._ // deriveDecoder
import org.http4s.Uri

// Data model
final case class PointsResponse(
  properties: PointsProperties
)

// Data model
final case class PointsProperties(
  forecast: Uri
)

// Companion object
object PointsResponse {
  // decodes from a string to a http4s uri, if it fails converts the error into a readable message
  implicit val uriDecoder: Decoder[Uri] = Decoder.decodeString.emap { str => Uri.fromString(str).leftMap(_.message)}
  implicit val propertiesDecoder: Decoder[PointsProperties] = deriveDecoder
  implicit val decoder: Decoder[PointsResponse] = deriveDecoder
}