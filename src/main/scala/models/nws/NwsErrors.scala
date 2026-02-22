package models.nws

// final = cannot be extended, useful for data models
final case class CoordinatesNotSupported(lat: Double, lon: Double)
  extends RuntimeException(s"Coordinates lat=$lat lon=$lon are not supported by the National Weather Service API")