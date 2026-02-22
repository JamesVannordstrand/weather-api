package models.nws

// JSON decoding with Circe
import cats.syntax.either._
import io.circe.Decoder
import io.circe.generic.semiauto._
import org.http4s.Uri

final case class PointsResponse(
  properties: PointsProperties
)

final case class PointsProperties(
  forecast: Uri
)

object PointsResponse {
  implicit val uriDecoder: Decoder[Uri] = Decoder.decodeString.emap { str => Uri.fromString(str).leftMap(_.message)}
  implicit val propertiesDecoder: Decoder[PointsProperties] = deriveDecoder
  implicit val decoder: Decoder[PointsResponse] = deriveDecoder
}